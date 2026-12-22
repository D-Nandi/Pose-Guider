package com.poseguider.app.ml

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PortraitMaskRefinerTest {

    @Test
    fun refineLiveMask_emptyOrNoPerson_returnsNull() {
        val refiner = PortraitMaskRefiner()
        val emptyMask = FloatArray(16 * 16) { 0.05f }

        val result = refiner.refineLiveMask(emptyMask, 16, 16, hasPoseLandmarks = false)

        assertNull(result)
    }

    @Test
    fun refineLiveMask_allForegroundGarbageWithoutPose_returnsNull() {
        val refiner = PortraitMaskRefiner()
        val fullMask = FloatArray(16 * 16) { 0.99f }

        val result = refiner.refineLiveMask(fullMask, 16, 16, hasPoseLandmarks = false)

        assertNull(result)
    }

    @Test
    fun refineLiveMask_suppressesIsolatedBackgroundSpeckleAndFillsInteriorHole() {
        val refiner = PortraitMaskRefiner()
        val w = 16
        val h = 16
        val raw = FloatArray(w * h) { 0f }

        // Solid person block in [6..12, 4..13]
        for (y in 4..13) {
            for (x in 6..12) {
                raw[y * w + x] = 0.92f
            }
        }
        // Isolated speckle in background at (1, 1)
        raw[1 * w + 1] = 0.85f
        // Interior hole inside torso at (9, 8)
        raw[8 * w + 9] = 0.10f

        val refined = refiner.refineLiveMask(raw, w, h, hasPoseLandmarks = true)
        assertNotNull(refined)
        val alpha = refined!!.alphaBytes

        val speckleAlpha = alpha[1 * w + 1].toInt() and 0xFF
        val holeAlpha = alpha[8 * w + 9].toInt() and 0xFF
        assertTrue("Isolated background speckle should be suppressed, was $speckleAlpha", speckleAlpha < 40)
        assertTrue("Interior torso hole should be filled, was $holeAlpha", holeAlpha > 180)
    }

    @Test
    fun refineLiveMask_temporalEmaDampsSubtleJitterWhileTrackingMotion() {
        val refiner = PortraitMaskRefiner()
        val w = 10
        val h = 10

        val frame1 = FloatArray(w * h) { 0f }
        for (y in 2..7) for (x in 3..6) frame1[y * w + x] = 0.85f
        refiner.refineLiveMask(frame1, w, h, hasPoseLandmarks = true)

        // Frame 2: slight boundary jitter at (2, 4) from 0.0 -> 0.40 (delta 0.40 -> damped)
        val frame2 = frame1.copyOf()
        frame2[4 * w + 2] = 0.38f
        val r2 = refiner.refineLiveMask(frame2, w, h, hasPoseLandmarks = true)!!
        val jitterAlpha = r2.alphaBytes[4 * w + 2].toInt() and 0xFF
        assertTrue("Small boundary jitter should be damped, got $jitterAlpha", jitterAlpha < 60)

        // Frame 3: large motion (person steps left into x=1..4) -> fast response
        val frame3 = FloatArray(w * h) { 0f }
        for (y in 2..7) for (x in 1..4) frame3[y * w + x] = 0.95f
        val r3 = refiner.refineLiveMask(frame3, w, h, hasPoseLandmarks = true)!!
        val movedAlpha = r3.alphaBytes[4 * w + 2].toInt() and 0xFF
        assertTrue("Real motion should respond quickly, got $movedAlpha", movedAlpha > 160)
    }

    @Test
    fun sampleBilinear_interpolatesMidpointSmoothly() {
        val mask = floatArrayOf(
            0f, 1f,
            0f, 1f
        )
        val mid = PortraitMaskRefiner.sampleBilinear(mask, 2, 2, 0.5f, 0.5f)
        assertEquals(0.5f, mid, 0.001f)
    }
}
