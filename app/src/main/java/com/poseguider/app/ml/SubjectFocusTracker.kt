package com.poseguider.app.ml

import com.poseguider.app.domain.model.LandmarkPoint
import kotlin.math.hypot

/**
 * Computes a stable, smoothed subject focus target from MediaPipe 33-point landmarks
 * (with optional segmentation mask centroid fallback) and arbitrates when an AI-assisted
 * autofocus trigger should occur.
 *
 * Prioritizes face center when reliable face landmarks are visible, falling back to
 * upper-body shoulder midpoint or torso center otherwise. Manual tap-to-focus always
 * takes priority, and transient frame drops are bridged by a grace window so focus
 * remains steady on the subject without hunting or dropping.
 */
class SubjectFocusTracker(
    private val smoothingAlpha: Float = DEFAULT_SMOOTHING_ALPHA,
    private val movementThreshold: Float = DEFAULT_MOVEMENT_THRESHOLD,
    private val minTriggerIntervalMs: Long = DEFAULT_MIN_TRIGGER_INTERVAL_MS,
    private val manualPriorityDurationMs: Long = DEFAULT_MANUAL_PRIORITY_DURATION_MS,
    private val missedFrameGraceMs: Long = DEFAULT_MISSED_FRAME_GRACE_MS,
    private val scaleChangeThreshold: Float = DEFAULT_SCALE_CHANGE_THRESHOLD
) {
    data class NormalizedPoint(val x: Float, val y: Float)

    private data class SubjectObservation(
        val point: NormalizedPoint,
        val apparentScale: Float?
    )

    private var smoothedTarget: NormalizedPoint? = null
    private var lastTriggeredTarget: NormalizedPoint? = null
    private var lastTriggeredScale: Float? = null
    private var lastTriggerTimeMs: Long = 0L
    private var missedFramesStartMs: Long = 0L
    private var manualOverrideUntilMs: Long = 0L
    private var pendingManualRelock: Boolean = false
    private var hasReleasedForLoss: Boolean = false

    /**
     * Notifies the tracker that the user manually tapped to focus, suppressing automatic
     * subject AF updates until [manualPriorityDurationMs] elapses, after which subject
     * focus can seamlessly re-lock.
     */
    fun notifyManualFocus(nowMs: Long) {
        manualOverrideUntilMs = nowMs + manualPriorityDurationMs
        pendingManualRelock = true
        hasReleasedForLoss = false
    }

    /**
     * Clears the last triggered focus anchor (e.g. if the camera HAL reported AF failure)
     * while preserving smoothed position so the next eligible frame retries locking.
     */
    fun invalidateLastTrigger() {
        lastTriggeredTarget = null
        lastTriggeredScale = null
    }

    /**
     * Resets tracking state (e.g. on camera switch, toggle off, or leaving CameraScreen).
     */
    fun reset() {
        smoothedTarget = null
        lastTriggeredTarget = null
        lastTriggeredScale = null
        lastTriggerTimeMs = 0L
        missedFramesStartMs = 0L
        manualOverrideUntilMs = 0L
        pendingManualRelock = false
        hasReleasedForLoss = false
    }

    /**
     * Returns true once when a previously tracked subject has remained absent past
     * [missedFrameGraceMs], signaling that any active subject AF lock should be released.
     */
    fun shouldReleaseSubjectLock(nowMs: Long): Boolean {
        if (nowMs < manualOverrideUntilMs) return false
        if (!hasReleasedForLoss &&
            lastTriggeredTarget != null &&
            missedFramesStartMs > 0L &&
            (nowMs - missedFramesStartMs) > missedFrameGraceMs
        ) {
            hasReleasedForLoss = true
            smoothedTarget = null
            lastTriggeredTarget = null
            lastTriggeredScale = null
            lastTriggerTimeMs = 0L
            return true
        }
        return false
    }

    /**
     * Evaluates landmarks (and optional [fallbackTarget] such as segmentation centroid) for the
     * current frame and returns a normalized [0..1] focus point ONLY when an autofocus trigger
     * should actually be issued.
     */
    fun evaluateFocusTrigger(
        landmarks: List<LandmarkPoint>,
        nowMs: Long,
        fallbackTarget: NormalizedPoint? = null
    ): NormalizedPoint? {
        if (nowMs < manualOverrideUntilMs) return null

        val observation = extractSubjectObservation(landmarks)
            ?: fallbackTarget?.let {
                SubjectObservation(
                    point = NormalizedPoint(
                        x = it.x.coerceIn(0.05f, 0.95f),
                        y = it.y.coerceIn(0.05f, 0.95f)
                    ),
                    apparentScale = null
                )
            }

        if (observation == null) {
            if (missedFramesStartMs == 0L) {
                missedFramesStartMs = nowMs
            } else if ((nowMs - missedFramesStartMs) > missedFrameGraceMs) {
                smoothedTarget = null
            }
            return null
        }

        val wasAbsentPastGrace = missedFramesStartMs > 0L &&
            (nowMs - missedFramesStartMs) > missedFrameGraceMs
        if (wasAbsentPastGrace) {
            smoothedTarget = null
            lastTriggeredTarget = null
            lastTriggeredScale = null
            lastTriggerTimeMs = 0L
        }

        missedFramesStartMs = 0L
        hasReleasedForLoss = false

        val rawTarget = observation.point
        val currentSmoothed = smoothedTarget?.let { prev ->
            NormalizedPoint(
                x = (prev.x + smoothingAlpha * (rawTarget.x - prev.x)).coerceIn(0.05f, 0.95f),
                y = (prev.y + smoothingAlpha * (rawTarget.y - prev.y)).coerceIn(0.05f, 0.95f)
            )
        } ?: NormalizedPoint(
            x = rawTarget.x.coerceIn(0.05f, 0.95f),
            y = rawTarget.y.coerceIn(0.05f, 0.95f)
        )
        smoothedTarget = currentSmoothed

        if (!pendingManualRelock && lastTriggerTimeMs > 0L && nowMs - lastTriggerTimeMs < minTriggerIntervalMs) {
            return null
        }

        val last = lastTriggeredTarget
        val movedEnough = last == null ||
            hypot(
                (currentSmoothed.x - last.x).toDouble(),
                (currentSmoothed.y - last.y).toDouble()
            ).toFloat() >= movementThreshold

        val prevScale = lastTriggeredScale
        val currScale = observation.apparentScale
        val scaledEnough = prevScale != null && currScale != null && prevScale > 0.02f &&
            (kotlin.math.abs(currScale - prevScale) / prevScale) >= scaleChangeThreshold

        if (!pendingManualRelock && !movedEnough && !scaledEnough) return null

        lastTriggeredTarget = currentSmoothed
        lastTriggeredScale = currScale
        lastTriggerTimeMs = nowMs
        pendingManualRelock = false
        return currentSmoothed
    }

    /**
     * Extracts the raw normalized [0..1] target (face center if visible, else shoulder/torso fallback).
     */
    fun extractSubjectTarget(landmarks: List<LandmarkPoint>): NormalizedPoint? {
        return extractSubjectObservation(landmarks)?.point
    }

    private fun extractSubjectObservation(landmarks: List<LandmarkPoint>): SubjectObservation? {
        if (landmarks.isEmpty()) return null
        val byIndex = landmarks.associateBy { it.index }

        val leftShoulder = byIndex[11]?.takeIf { it.visibility >= BODY_VISIBILITY_THRESHOLD && it.inBounds() }
        val rightShoulder = byIndex[12]?.takeIf { it.visibility >= BODY_VISIBILITY_THRESHOLD && it.inBounds() }
        val leftEye = byIndex[2]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }
        val rightEye = byIndex[5]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }

        val apparentScale = when {
            leftShoulder != null && rightShoulder != null -> hypot(
                (leftShoulder.x - rightShoulder.x).toDouble(),
                (leftShoulder.y - rightShoulder.y).toDouble()
            ).toFloat()
            leftEye != null && rightEye != null -> hypot(
                (leftEye.x - rightEye.x).toDouble(),
                (leftEye.y - rightEye.y).toDouble()
            ).toFloat() * 3.0f
            else -> null
        }

        // 1. Face landmarks: Nose (0), Left Eye (2), Right Eye (5), Left Ear (7), Right Ear (8)
        val nose = byIndex[0]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }
        val leftEar = byIndex[7]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }
        val rightEar = byIndex[8]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }

        val facePoints = listOfNotNull(nose, nose, leftEye, rightEye, leftEar, rightEar)
        if (nose != null || facePoints.size >= 2) {
            val avgX = facePoints.map { it.x }.average().toFloat()
            val avgY = facePoints.map { it.y }.average().toFloat()
            return SubjectObservation(NormalizedPoint(avgX, avgY), apparentScale)
        }

        // 2. Mouth fallback (9, 10) for partial/close-up face poses
        val mouthLeft = byIndex[9]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }
        val mouthRight = byIndex[10]?.takeIf { it.visibility >= FACE_VISIBILITY_THRESHOLD && it.inBounds() }
        if (mouthLeft != null && mouthRight != null) {
            return SubjectObservation(
                NormalizedPoint(
                    x = (mouthLeft.x + mouthRight.x) * 0.5f,
                    y = ((mouthLeft.y + mouthRight.y) * 0.5f - 0.03f).coerceIn(0.05f, 0.95f)
                ),
                apparentScale
            )
        }

        // 3. Fallback: Upper-body shoulder landmarks (11, 12)
        if (leftShoulder != null && rightShoulder != null) {
            return SubjectObservation(
                NormalizedPoint(
                    x = (leftShoulder.x + rightShoulder.x) * 0.5f,
                    y = ((leftShoulder.y + rightShoulder.y) * 0.5f - 0.04f).coerceIn(0.05f, 0.95f)
                ),
                apparentScale
            )
        }
        val singleShoulder = leftShoulder ?: rightShoulder
        if (singleShoulder != null) {
            return SubjectObservation(
                NormalizedPoint(
                    x = singleShoulder.x,
                    y = (singleShoulder.y - 0.04f).coerceIn(0.05f, 0.95f)
                ),
                apparentScale
            )
        }

        // 4. Torso/hip fallback (23, 24) when head & shoulders are temporarily out of frame
        val leftHip = byIndex[23]?.takeIf { it.visibility >= BODY_VISIBILITY_THRESHOLD && it.inBounds() }
        val rightHip = byIndex[24]?.takeIf { it.visibility >= BODY_VISIBILITY_THRESHOLD && it.inBounds() }
        if (leftHip != null && rightHip != null) {
            return SubjectObservation(
                NormalizedPoint(
                    x = (leftHip.x + rightHip.x) * 0.5f,
                    y = ((leftHip.y + rightHip.y) * 0.5f - 0.12f).coerceIn(0.05f, 0.95f)
                ),
                apparentScale
            )
        }

        return null
    }

    private fun LandmarkPoint.inBounds(): Boolean {
        return x in 0.02f..0.98f && y in 0.02f..0.98f
    }

    companion object {
        const val DEFAULT_SMOOTHING_ALPHA = 0.28f
        const val DEFAULT_MOVEMENT_THRESHOLD = 0.075f
        const val DEFAULT_MIN_TRIGGER_INTERVAL_MS = 1600L
        const val DEFAULT_MANUAL_PRIORITY_DURATION_MS = 5000L
        const val DEFAULT_MISSED_FRAME_GRACE_MS = 1100L
        const val DEFAULT_SCALE_CHANGE_THRESHOLD = 0.22f
        private const val FACE_VISIBILITY_THRESHOLD = 0.50f
        private const val BODY_VISIBILITY_THRESHOLD = 0.45f

        /**
         * Computes an upper-body/head-biased normalized focus target from a refined 8-bit
         * portrait segmentation alpha mask when pose landmarks are temporarily unavailable.
         */
        fun extractMaskFocusTarget(
            maskAlphaBytes: ByteArray,
            width: Int,
            height: Int
        ): NormalizedPoint? {
            if (width <= 0 || height <= 0 || maskAlphaBytes.size < width * height) return null
            val step = if (width * height > 16384) 2 else 1
            var sumX = 0.0
            var sumY = 0.0
            var count = 0
            var minY = height

            var y = 0
            while (y < height) {
                val row = y * width
                var x = 0
                while (x < width) {
                    val alpha = maskAlphaBytes[row + x].toInt() and 0xFF
                    if (alpha >= 140) {
                        sumX += x.toDouble()
                        sumY += y.toDouble()
                        if (y < minY) minY = y
                        count++
                    }
                    x += step
                }
                y += step
            }

            if (count < 8) return null
            val avgX = (sumX / count) / width.toDouble()
            val avgY = (sumY / count) / height.toDouble()
            val topY = minY.toDouble() / height.toDouble()
            // Bias upward from mask centroid toward head/shoulders
            val focusY = topY + (avgY - topY) * 0.35
            return NormalizedPoint(
                x = avgX.toFloat().coerceIn(0.05f, 0.95f),
                y = focusY.toFloat().coerceIn(0.05f, 0.95f)
            )
        }
    }
}
