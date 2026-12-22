package com.poseguider.app.domain.usecase

import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.domain.model.PoseGuide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * TDD Unit Test Suite for Scale-Invariant 3D Pose Matching & Debounce Engine.
 */
class CalculatePoseMatchUseCaseTest {

    private lateinit var useCase: CalculatePoseMatchUseCase

    @Before
    fun setUp() {
        useCase = CalculatePoseMatchUseCase()
    }

    @Test
    fun computeInteriorAngle_perpendicularVectors_returns90Degrees() {
        val a = LandmarkPoint(index = 1, x = 0.0f, y = 1.0f, z = 0.0f)
        val vertexB = LandmarkPoint(index = 2, x = 0.0f, y = 0.0f, z = 0.0f)
        val c = LandmarkPoint(index = 3, x = 1.0f, y = 0.0f, z = 0.0f)

        val angle = useCase.computeInteriorAngleDegrees(a, vertexB, c)

        assertEquals(90.0f, angle, 0.01f)
    }

    @Test
    fun computeInteriorAngle_straightLine_returns180Degrees() {
        val a = LandmarkPoint(index = 1, x = 0.0f, y = -1.0f, z = 0.0f)
        val vertexB = LandmarkPoint(index = 2, x = 0.0f, y = 0.0f, z = 0.0f)
        val c = LandmarkPoint(index = 3, x = 0.0f, y = 1.0f, z = 0.0f)

        val angle = useCase.computeInteriorAngleDegrees(a, vertexB, c)

        assertEquals(180.0f, angle, 0.01f)
    }

    @Test
    fun computeInteriorAngle_collinearSameDirection_returns0Degrees() {
        val a = LandmarkPoint(index = 1, x = 0.0f, y = 1.0f, z = 0.0f)
        val vertexB = LandmarkPoint(index = 2, x = 0.0f, y = 0.0f, z = 0.0f)
        val c = LandmarkPoint(index = 3, x = 0.0f, y = 2.0f, z = 0.0f)

        val angle = useCase.computeInteriorAngleDegrees(a, vertexB, c)

        assertEquals(0.0f, angle, 0.01f)
    }

    @Test
    fun computeTorsoAlignment_identicalTorso_returns100Percent() {
        val landmarks = mapOf(
            CalculatePoseMatchUseCase.LEFT_SHOULDER to LandmarkPoint(CalculatePoseMatchUseCase.LEFT_SHOULDER, x = 0.6f, y = 0.2f),
            CalculatePoseMatchUseCase.RIGHT_SHOULDER to LandmarkPoint(CalculatePoseMatchUseCase.RIGHT_SHOULDER, x = 0.4f, y = 0.2f),
            CalculatePoseMatchUseCase.LEFT_HIP to LandmarkPoint(CalculatePoseMatchUseCase.LEFT_HIP, x = 0.55f, y = 0.5f),
            CalculatePoseMatchUseCase.RIGHT_HIP to LandmarkPoint(CalculatePoseMatchUseCase.RIGHT_HIP, x = 0.45f, y = 0.5f)
        )

        val score = useCase.computeTorsoAlignment(landmarks, landmarks)

        assertNotNull(score)
        assertEquals(100.0f, score!!, 0.01f)
    }

    @Test
    fun invoke_scaleInvariance_producesIdenticalScoreRegardlessOfDistance() {
        val baseLandmarks = listOf(
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_SHOULDER, x = 0.5f, y = 0.2f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_ELBOW, x = 0.6f, y = 0.4f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_WRIST, x = 0.55f, y = 0.6f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_HIP, x = 0.48f, y = 0.5f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_KNEE, x = 0.49f, y = 0.7f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_ANKLE, x = 0.50f, y = 0.9f)
        )

        val scaledLandmarks = baseLandmarks.map {
            it.copy(x = (it.x * 1.5f) - 0.1f, y = (it.y * 1.5f) - 0.1f)
        }

        val guide = PoseGuide(
            id = "test_guide",
            title = "Test Guide",
            category = "solo",
            framingHint = "test",
            landmarks = baseLandmarks
        )

        val resultBase = useCase(baseLandmarks, guide, currentTimeMs = 0L)
        useCase.resetSmoothing()
        val resultScaled = useCase(scaledLandmarks, guide, currentTimeMs = 0L)

        assertEquals(resultBase.score, resultScaled.score)
        assertEquals(100, resultScaled.score)
    }

    @Test
    fun invoke_debouncing_requires300msContinuousMatchBeforeLocking() {
        val landmarks = listOf(
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_SHOULDER, x = 0.5f, y = 0.2f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_ELBOW, x = 0.6f, y = 0.4f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_WRIST, x = 0.55f, y = 0.6f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_HIP, x = 0.48f, y = 0.5f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_KNEE, x = 0.49f, y = 0.7f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_ANKLE, x = 0.50f, y = 0.9f)
        )

        val guide = PoseGuide(
            id = "test_guide",
            title = "Test Guide",
            category = "solo",
            framingHint = "test",
            landmarks = landmarks
        )

        // Frame 1 at t = 0ms: Match is 100%, but debounce has not elapsed yet
        val r0 = useCase(landmarks, guide, currentTimeMs = 0L)
        assertTrue(r0.score >= 85)
        assertFalse(r0.isAligned)

        // Frame 2 at t = 150ms: Still waiting for 300ms window
        val r150 = useCase(landmarks, guide, currentTimeMs = 150L)
        assertFalse(r150.isAligned)

        // Frame 3 at t = 301ms: 300ms elapsed, alignment locks!
        val r301 = useCase(landmarks, guide, currentTimeMs = 301L)
        assertTrue(r301.isAligned)
    }

    @Test
    fun invoke_occludedJoints_ignoredWithoutCrashing() {
        val landmarksWithOcclusion = listOf(
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_SHOULDER, x = 0.5f, y = 0.2f, visibility = 0.9f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_ELBOW, x = 0.6f, y = 0.4f, visibility = 0.1f), // Occluded
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_WRIST, x = 0.55f, y = 0.6f, visibility = 0.9f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_HIP, x = 0.48f, y = 0.5f, visibility = 0.9f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_KNEE, x = 0.49f, y = 0.7f, visibility = 0.9f),
            LandmarkPoint(index = CalculatePoseMatchUseCase.LEFT_ANKLE, x = 0.50f, y = 0.9f, visibility = 0.9f)
        )

        val guide = PoseGuide(
            id = "test_guide",
            title = "Test Guide",
            category = "solo",
            framingHint = "test",
            landmarks = landmarksWithOcclusion
        )

        val result = useCase(landmarksWithOcclusion, guide, currentTimeMs = 0L)
        assertFalse(result.matchedJoints.contains("Left Elbow"))
        assertTrue(result.score > 0)
    }
}
