package com.poseguider.app.ml

import com.poseguider.app.domain.model.LandmarkPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SubjectFocusTrackerTest {

    @Test
    fun extractSubjectTarget_prefersVisibleFaceOverShoulders() {
        val tracker = SubjectFocusTracker()
        val landmarks = listOf(
            LandmarkPoint(0, "NOSE", 0.50f, 0.20f, visibility = 0.95f),
            LandmarkPoint(2, "LEFT_EYE", 0.53f, 0.18f, visibility = 0.90f),
            LandmarkPoint(5, "RIGHT_EYE", 0.47f, 0.18f, visibility = 0.90f),
            LandmarkPoint(11, "LEFT_SHOULDER", 0.60f, 0.45f, visibility = 0.95f),
            LandmarkPoint(12, "RIGHT_SHOULDER", 0.40f, 0.45f, visibility = 0.95f)
        )

        val target = tracker.extractSubjectTarget(landmarks)
        assertNotNull(target)
        assertEquals(0.50f, target!!.x, 0.01f)
        assertEquals(0.19f, target.y, 0.02f)
    }

    @Test
    fun extractSubjectTarget_fallsBackToShouldersWhenFaceOccluded() {
        val tracker = SubjectFocusTracker()
        val landmarks = listOf(
            LandmarkPoint(0, "NOSE", 0.50f, 0.20f, visibility = 0.10f),
            LandmarkPoint(11, "LEFT_SHOULDER", 0.60f, 0.44f, visibility = 0.90f),
            LandmarkPoint(12, "RIGHT_SHOULDER", 0.40f, 0.44f, visibility = 0.90f)
        )

        val target = tracker.extractSubjectTarget(landmarks)
        assertNotNull(target)
        assertEquals(0.50f, target!!.x, 0.01f)
        assertEquals(0.40f, target.y, 0.01f)
    }

    @Test
    fun evaluateFocusTrigger_throttlesAndRespectsDeadbandAndManualPriority() {
        val tracker = SubjectFocusTracker(
            smoothingAlpha = 0.5f,
            movementThreshold = 0.08f,
            minTriggerIntervalMs = 1500L,
            manualPriorityDurationMs = 5000L
        )
        val personCenter = listOf(
            LandmarkPoint(0, "NOSE", 0.50f, 0.30f, visibility = 0.95f)
        )

        // Initial detection triggers immediately
        val first = tracker.evaluateFocusTrigger(personCenter, nowMs = 2000L)
        assertNotNull(first)

        // Small jitter within deadband does not retrigger even after cooldown
        val smallJitter = listOf(LandmarkPoint(0, "NOSE", 0.52f, 0.31f, visibility = 0.95f))
        assertNull(tracker.evaluateFocusTrigger(smallJitter, nowMs = 5000L))

        // Large movement within throttle window is suppressed
        val movedFar = listOf(LandmarkPoint(0, "NOSE", 0.80f, 0.30f, visibility = 0.95f))
        assertNull(tracker.evaluateFocusTrigger(movedFar, nowMs = 2500L))

        // Large movement after throttle window triggers
        val triggeredAfterCooldown = tracker.evaluateFocusTrigger(movedFar, nowMs = 4000L)
        assertNotNull(triggeredAfterCooldown)

        // Manual tap suppresses automatic triggers for 5000ms
        tracker.notifyManualFocus(nowMs = 4500L)
        val movedAgain = listOf(LandmarkPoint(0, "NOSE", 0.20f, 0.30f, visibility = 0.95f))
        assertNull(tracker.evaluateFocusTrigger(movedAgain, nowMs = 7000L))

        // After manual lock expires, automatic tracking resumes
        assertNotNull(tracker.evaluateFocusTrigger(movedAgain, nowMs = 10000L))
    }

    @Test
    fun evaluateFocusTrigger_bridgesBriefDropoutAndReleasesAfterGracePeriod() {
        val tracker = SubjectFocusTracker(
            smoothingAlpha = 0.5f,
            movementThreshold = 0.08f,
            minTriggerIntervalMs = 1500L,
            missedFrameGraceMs = 1000L
        )
        val person = listOf(LandmarkPoint(0, "NOSE", 0.50f, 0.25f, visibility = 0.95f))

        assertNotNull(tracker.evaluateFocusTrigger(person, nowMs = 1000L))

        // Brief 400ms landmark dropout does NOT release lock and does NOT retrigger if still
        assertNull(tracker.evaluateFocusTrigger(emptyList(), nowMs = 1400L))
        assertEquals(false, tracker.shouldReleaseSubjectLock(nowMs = 1400L))
        assertNull(tracker.evaluateFocusTrigger(person, nowMs = 1800L))
        assertNull(tracker.evaluateFocusTrigger(person, nowMs = 3000L))

        // Prolonged >1000ms absence triggers lock release once, then re-locks when subject returns
        assertNull(tracker.evaluateFocusTrigger(emptyList(), nowMs = 3200L))
        assertEquals(false, tracker.shouldReleaseSubjectLock(nowMs = 3800L))
        assertNull(tracker.evaluateFocusTrigger(emptyList(), nowMs = 4500L))
        assertEquals(true, tracker.shouldReleaseSubjectLock(nowMs = 4500L))
        assertEquals(false, tracker.shouldReleaseSubjectLock(nowMs = 4600L))

        assertNotNull(tracker.evaluateFocusTrigger(person, nowMs = 5000L))
    }

    @Test
    fun evaluateFocusTrigger_retriggersOnDepthScaleChangeAndManualRelock() {
        val tracker = SubjectFocusTracker(
            smoothingAlpha = 0.5f,
            movementThreshold = 0.08f,
            minTriggerIntervalMs = 1000L,
            manualPriorityDurationMs = 5000L,
            scaleChangeThreshold = 0.20f
        )
        val farSubject = listOf(
            LandmarkPoint(0, "NOSE", 0.50f, 0.25f, visibility = 0.95f),
            LandmarkPoint(11, "LEFT_SHOULDER", 0.58f, 0.40f, visibility = 0.95f),
            LandmarkPoint(12, "RIGHT_SHOULDER", 0.42f, 0.40f, visibility = 0.95f)
        )
        assertNotNull(tracker.evaluateFocusTrigger(farSubject, nowMs = 1000L))

        // Subject steps closer (same X/Y center, shoulder span doubles from 0.16 to 0.32)
        val closerSubject = listOf(
            LandmarkPoint(0, "NOSE", 0.50f, 0.25f, visibility = 0.95f),
            LandmarkPoint(11, "LEFT_SHOULDER", 0.66f, 0.40f, visibility = 0.95f),
            LandmarkPoint(12, "RIGHT_SHOULDER", 0.34f, 0.40f, visibility = 0.95f)
        )
        assertNotNull(tracker.evaluateFocusTrigger(closerSubject, nowMs = 2500L))

        // Manual tap while subject stays still -> after 5000ms manual expiry, re-locks automatically
        tracker.notifyManualFocus(nowMs = 3000L)
        assertNull(tracker.evaluateFocusTrigger(closerSubject, nowMs = 7000L))
        assertNotNull(tracker.evaluateFocusTrigger(closerSubject, nowMs = 8200L))
    }

    @Test
    fun extractMaskFocusTarget_biasesTowardUpperBodyCenter() {
        val w = 20
        val h = 20
        val mask = ByteArray(w * h)
        // Person occupies x=[6..14], y=[4..18]
        for (y in 4..18) {
            for (x in 6..14) {
                mask[y * w + x] = 240.toByte()
            }
        }
        val target = SubjectFocusTracker.extractMaskFocusTarget(mask, w, h)
        assertNotNull(target)
        assertEquals(0.50f, target!!.x, 0.05f)
        // Top=0.20, avgY=0.55 -> biased upper target ~ 0.32
        assertEquals(0.32f, target.y, 0.06f)
    }
}
