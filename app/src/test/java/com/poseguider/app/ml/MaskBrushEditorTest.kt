package com.poseguider.app.ml

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaskBrushEditorTest {

    @Test
    fun computeFitRect_centersPortraitImageInTallContainer() {
        // 100x200 image in 400x400 container -> drawn 200x400 centered at left=100, top=0
        val rect = MaskBrushEditor.computeFitRect(
            containerWidth = 400f,
            containerHeight = 400f,
            imageWidth = 100,
            imageHeight = 200
        )
        assertEquals(100f, rect.left, 0.01f)
        assertEquals(0f, rect.top, 0.01f)
        assertEquals(200f, rect.width, 0.01f)
        assertEquals(400f, rect.height, 0.01f)

        val center = MaskBrushEditor.containerToImageNorm(200f, 200f, rect)
        assertNotNull(center)
        assertEquals(0.5f, center!!.x, 0.001f)
        assertEquals(0.5f, center.y, 0.001f)

        // Touch far outside drawn image returns null
        assertNull(MaskBrushEditor.containerToImageNorm(10f, 200f, rect))
    }

    @Test
    fun paintStrokeSegment_brushAddsAndRemoveErasesSmoothly() {
        val w = 40
        val h = 40
        val mask = FloatArray(w * h) { 0f }

        // Brush across horizontal middle
        MaskBrushEditor.paintStrokeSegment(
            mask = mask,
            maskW = w,
            maskH = h,
            startNorm = MaskBrushEditor.NormPoint(0.2f, 0.5f),
            endNorm = MaskBrushEditor.NormPoint(0.8f, 0.5f),
            radiusNorm = 0.10f,
            isBrush = true
        )
        assertTrue(mask[20 * w + 20] > 0.9f)
        assertTrue(mask[20 * w + 10] > 0.8f)
        assertEquals(0f, mask[2 * w + 2], 0.001f)

        // Remove center portion
        MaskBrushEditor.paintStrokeSegment(
            mask = mask,
            maskW = w,
            maskH = h,
            startNorm = MaskBrushEditor.NormPoint(0.5f, 0.5f),
            endNorm = MaskBrushEditor.NormPoint(0.5f, 0.5f),
            radiusNorm = 0.12f,
            isBrush = false
        )
        assertTrue(mask[20 * w + 20] < 0.1f)
        // Left side of brushed stroke stays intact
        assertTrue(mask[20 * w + 10] > 0.8f)
    }
}
