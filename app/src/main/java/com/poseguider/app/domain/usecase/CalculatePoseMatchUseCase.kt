package com.poseguider.app.domain.usecase

import com.poseguider.app.domain.model.AlignmentResult
import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.domain.model.PoseGuide
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.sqrt

/**
 * Scale- and distance-invariant mathematical pose alignment evaluator.
 * Computes 3D interior angles across key skeletal joints using vector dot products,
 * combined with torso-normalized spatial proportions.
 *
 * Implements exponential moving average (EMA) smoothing and temporal debouncing
 * to prevent flickering on live video feeds.
 */
class CalculatePoseMatchUseCase {

    private var smoothedScore: Float = 0.0f
    private var lockStartTime: Long? = null

    companion object {
        const val NOSE = 0
        const val LEFT_SHOULDER = 11
        const val RIGHT_SHOULDER = 12
        const val LEFT_ELBOW = 13
        const val RIGHT_ELBOW = 14
        const val LEFT_WRIST = 15
        const val RIGHT_WRIST = 16
        const val LEFT_HIP = 23
        const val RIGHT_HIP = 24
        const val LEFT_KNEE = 25
        const val RIGHT_KNEE = 26
        const val LEFT_ANKLE = 27
        const val RIGHT_ANKLE = 28

        private const val DEFAULT_TOLERANCE_DEGREES = 20.0f
        private const val EMA_ALPHA = 0.35f
        private const val TORSO_WEIGHT = 0.20f
        private const val ANGULAR_WEIGHT = 0.80f
    }

    data class JointDefinition(
        val name: String,
        val proximalIndex: Int,
        val vertexIndex: Int,
        val distalIndex: Int,
        val toleranceDegrees: Float = DEFAULT_TOLERANCE_DEGREES
    )

    private val monitoredJoints = listOf(
        JointDefinition("Left Elbow", LEFT_SHOULDER, LEFT_ELBOW, LEFT_WRIST),
        JointDefinition("Right Elbow", RIGHT_SHOULDER, RIGHT_ELBOW, RIGHT_WRIST),
        JointDefinition("Left Shoulder", LEFT_HIP, LEFT_SHOULDER, LEFT_ELBOW),
        JointDefinition("Right Shoulder", RIGHT_HIP, RIGHT_SHOULDER, RIGHT_ELBOW),
        JointDefinition("Left Hip", LEFT_SHOULDER, LEFT_HIP, LEFT_KNEE),
        JointDefinition("Right Hip", RIGHT_SHOULDER, RIGHT_HIP, RIGHT_KNEE),
        JointDefinition("Left Knee", LEFT_HIP, LEFT_KNEE, LEFT_ANKLE),
        JointDefinition("Right Knee", RIGHT_HIP, RIGHT_KNEE, RIGHT_ANKLE)
    )

    operator fun invoke(
        liveLandmarks: List<LandmarkPoint>,
        guide: PoseGuide,
        currentTimeMs: Long = System.currentTimeMillis()
    ): AlignmentResult {
        if (liveLandmarks.isEmpty() || guide.landmarks.isEmpty()) {
            resetSmoothing()
            return AlignmentResult.Idle
        }

        val liveMap = liveLandmarks.associateBy { it.index }
        val guideMap = guide.landmarks.associateBy { it.index }

        val matchedJoints = mutableListOf<String>()
        val mismatchedJoints = mutableListOf<String>()
        var weightedScoreSum = 0.0f
        var totalWeight = 0.0f

        // 1. Angular vector comparisons across skeletal joints
        for (joint in monitoredJoints) {
            val liveA = liveMap[joint.proximalIndex]
            val liveB = liveMap[joint.vertexIndex]
            val liveC = liveMap[joint.distalIndex]

            val guideA = guideMap[joint.proximalIndex]
            val guideB = guideMap[joint.vertexIndex]
            val guideC = guideMap[joint.distalIndex]

            if (liveA == null || liveB == null || liveC == null ||
                guideA == null || guideB == null || guideC == null
            ) {
                continue
            }

            val minLiveVis = minOf(liveA.visibility, liveB.visibility, liveC.visibility)
            val minGuideVis = minOf(guideA.visibility, guideB.visibility, guideC.visibility)
            if (minLiveVis < 0.5f || minGuideVis < 0.5f) {
                continue
            }

            val liveAngle = computeInteriorAngleDegrees(liveA, liveB, liveC)
            val guideAngle = computeInteriorAngleDegrees(guideA, guideB, guideC)

            val angularDelta = abs(liveAngle - guideAngle)
            val jointScore = maxOf(0.0f, 1.0f - (angularDelta / joint.toleranceDegrees))

            val weight = minLiveVis * minGuideVis
            weightedScoreSum += jointScore * weight
            totalWeight += weight

            if (angularDelta <= joint.toleranceDegrees) {
                matchedJoints.add(joint.name)
            } else {
                mismatchedJoints.add(joint.name)
            }
        }

        if (totalWeight <= 0.0f) {
            resetSmoothing()
            return AlignmentResult.Idle
        }

        val angularScore = (weightedScoreSum / totalWeight) * 100.0f

        // 2. Torso Inclination & Spatial Proportion Metric
        val torsoScore = computeTorsoAlignment(liveMap, guideMap)

        // Combine angular and torso scores
        val instantaneousScore = if (torsoScore != null) {
            (angularScore * ANGULAR_WEIGHT) + (torsoScore * TORSO_WEIGHT)
        } else {
            angularScore
        }

        // Exponential Moving Average (EMA) to smooth out sensor jitter
        smoothedScore = if (smoothedScore == 0.0f) {
            instantaneousScore
        } else {
            (EMA_ALPHA * instantaneousScore) + ((1.0f - EMA_ALPHA) * smoothedScore)
        }

        val finalIntScore = smoothedScore.toInt().coerceIn(0, 100)
        val meetsThreshold = finalIntScore >= AlignmentResult.ALIGNMENT_THRESHOLD_PERCENT

        // Debounce: must sustain threshold for at least 300ms before locking
        val isDebouncedAligned = if (meetsThreshold) {
            if (lockStartTime == null) {
                lockStartTime = currentTimeMs
                false
            } else {
                (currentTimeMs - lockStartTime!!) >= AlignmentResult.DEBOUNCE_DURATION_MS
            }
        } else {
            lockStartTime = null
            false
        }

        return AlignmentResult(
            score = finalIntScore,
            isAligned = isDebouncedAligned,
            matchedJoints = matchedJoints,
            mismatchedJoints = mismatchedJoints,
            confidence = totalWeight / monitoredJoints.size
        )
    }

    /**
     * Evaluates torso lean angle against the vertical axis, normalized to torso length.
     */
    fun computeTorsoAlignment(
        liveMap: Map<Int, LandmarkPoint>,
        guideMap: Map<Int, LandmarkPoint>
    ): Float? {
        val liveLS = liveMap[LEFT_SHOULDER] ?: return null
        val liveRS = liveMap[RIGHT_SHOULDER] ?: return null
        val liveLH = liveMap[LEFT_HIP] ?: return null
        val liveRH = liveMap[RIGHT_HIP] ?: return null

        val guideLS = guideMap[LEFT_SHOULDER] ?: return null
        val guideRS = guideMap[RIGHT_SHOULDER] ?: return null
        val guideLH = guideMap[LEFT_HIP] ?: return null
        val guideRH = guideMap[RIGHT_HIP] ?: return null

        val liveMidShoulderX = (liveLS.x + liveRS.x) / 2f
        val liveMidShoulderY = (liveLS.y + liveRS.y) / 2f
        val liveMidHipX = (liveLH.x + liveRH.x) / 2f
        val liveMidHipY = (liveLH.y + liveRH.y) / 2f

        val guideMidShoulderX = (guideLS.x + guideRS.x) / 2f
        val guideMidShoulderY = (guideLS.y + guideRS.y) / 2f
        val guideMidHipX = (guideLH.x + guideRH.x) / 2f
        val guideMidHipY = (guideLH.y + guideRH.y) / 2f

        // Torso vector from mid-hip to mid-shoulder
        val liveTorsoDx = liveMidShoulderX - liveMidHipX
        val liveTorsoDy = liveMidShoulderY - liveMidHipY
        val guideTorsoDx = guideMidShoulderX - guideMidHipX
        val guideTorsoDy = guideMidShoulderY - guideMidHipY

        val liveTorsoLen = sqrt((liveTorsoDx * liveTorsoDx) + (liveTorsoDy * liveTorsoDy))
        val guideTorsoLen = sqrt((guideTorsoDx * guideTorsoDx) + (guideTorsoDy * guideTorsoDy))

        if (liveTorsoLen <= 0.0001f || guideTorsoLen <= 0.0001f) return null

        // Vector dot product of normalized torso vectors
        val dot = ((liveTorsoDx * guideTorsoDx) + (liveTorsoDy * guideTorsoDy)) / (liveTorsoLen * guideTorsoLen)
        val clampedDot = dot.coerceIn(-1.0f, 1.0f)
        val angleDeltaDeg = Math.toDegrees(acos(clampedDot.toDouble())).toFloat()

        return maxOf(0.0f, 100.0f - (angleDeltaDeg / 15.0f * 100.0f))
    }

    /**
     * Computes the 3D interior angle at vertex B formed by rays BA and BC.
     * Returns angle in degrees [0.0, 180.0].
     */
    fun computeInteriorAngleDegrees(
        a: LandmarkPoint,
        b: LandmarkPoint,
        c: LandmarkPoint
    ): Float {
        val uX = a.x - b.x
        val uY = a.y - b.y
        val uZ = a.z - b.z

        val vX = c.x - b.x
        val vY = c.y - b.y
        val vZ = c.z - b.z

        val dot = (uX * vX) + (uY * vY) + (uZ * vZ)
        val magU = sqrt((uX * uX) + (uY * uY) + (uZ * uZ))
        val magV = sqrt((vX * vX) + (vY * vY) + (vZ * vZ))

        if (magU <= 0.0001f || magV <= 0.0001f) {
            return 0.0f
        }

        val cosAngle = (dot / (magU * magV)).coerceIn(-1.0f, 1.0f)
        return Math.toDegrees(acos(cosAngle.toDouble())).toFloat()
    }

    fun resetSmoothing() {
        smoothedScore = 0.0f
        lockStartTime = null
    }
}
