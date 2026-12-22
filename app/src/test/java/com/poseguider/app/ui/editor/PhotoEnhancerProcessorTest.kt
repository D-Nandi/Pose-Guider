package com.poseguider.app.ui.editor

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoEnhancerProcessorTest {

    private fun argb(r: Int, g: Int, b: Int): Int {
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun red(px: Int) = (px shr 16) and 0xFF
    private fun green(px: Int) = (px shr 8) and 0xFF
    private fun blue(px: Int) = px and 0xFF

    @Test
    fun processPixels_neutralStateLeavesImageUnchanged() {
        val w = 4
        val h = 4
        val original = IntArray(w * h) { i -> argb(60 + i * 5, 100, 140) }
        val copy = original.copyOf()

        PhotoEnhancerProcessor.processPixels(copy, w, h, PhotoEditState())

        assertArrayEquals(original, copy)
        assertFalse(PhotoEditState().hasAnyChanges)
    }

    @Test
    fun processPixels_brightnessAndSaturationAndWarmthAdjustCorrectly() {
        val w = 4
        val h = 4
        val basePixel = argb(100, 110, 120)

        // Brighter
        val bright = IntArray(w * h) { basePixel }
        PhotoEnhancerProcessor.processPixels(
            bright, w, h,
            PhotoEditState(adjustments = PhotoAdjustments(brightness = 0.5f))
        )
        assertTrue(red(bright[0]) > 100 && green(bright[0]) > 110 && blue(bright[0]) > 120)

        // Desaturated (-1.0) -> channels converge toward luminance
        val gray = IntArray(w * h) { argb(200, 80, 40) }
        PhotoEnhancerProcessor.processPixels(
            gray, w, h,
            PhotoEditState(adjustments = PhotoAdjustments(saturation = -1.0f))
        )
        val spread = maxOf(red(gray[0]), green(gray[0]), blue(gray[0])) -
            minOf(red(gray[0]), green(gray[0]), blue(gray[0]))
        assertTrue("Desaturated pixel channels should be close, spread=$spread", spread < 25)

        // Warmth (+0.8) -> red rises, blue drops relative to neutral gray
        val warm = IntArray(w * h) { argb(128, 128, 128) }
        PhotoEnhancerProcessor.processPixels(
            warm, w, h,
            PhotoEditState(adjustments = PhotoAdjustments(warmth = 0.8f))
        )
        assertTrue(red(warm[0]) > blue(warm[0]))
    }

    @Test
    fun processPixels_clarityEnhancesEdgeContrastAndAutoEnhanceMarksDirty() {
        val w = 8
        val h = 8
        val pixels = IntArray(w * h) { idx ->
            val x = idx % w
            if (x < 4) argb(90, 90, 90) else argb(150, 150, 150)
        }
        val state = PhotoEditState(
            adjustments = PhotoAdjustments(clarity = 1.0f)
        )
        PhotoEnhancerProcessor.processPixels(pixels, w, h, state)

        // Across the step edge (x=3 vs x=4), clarity boosts edge separation
        val leftOfEdge = red(pixels[4 * w + 3])
        val rightOfEdge = red(pixels[4 * w + 4])
        assertTrue(leftOfEdge < 90)
        assertTrue(rightOfEdge > 150)
        assertTrue(PhotoEditState(autoEnhance = true).hasAnyChanges)
    }

    @Test
    fun processPixels_filterIntensityZeroMatchesOriginalAndBwNoirIsGrayscale() {
        val w = 6
        val h = 6
        val original = IntArray(w * h) { argb(180, 95, 60) }

        val zeroIntensity = original.copyOf()
        PhotoEnhancerProcessor.processPixels(
            zeroIntensity, w, h,
            PhotoEditState(filter = StudioFilter.GOLDEN_HOUR, filterIntensity = 0f)
        )
        assertArrayEquals(original, zeroIntensity)

        val bw = original.copyOf()
        PhotoEnhancerProcessor.processPixels(
            bw, w, h,
            PhotoEditState(filter = StudioFilter.BW_NOIR, filterIntensity = 1f)
        )
        val center = bw[(h / 2) * w + (w / 2)]
        assertEquals(red(center), green(center))
        assertEquals(green(center), blue(center))
    }

    @Test
    fun adjustmentTool_updateAndGetClampWithinBounds() {
        var adj = PhotoAdjustments()
        adj = AdjustmentTool.AMBIENCE.updateValue(adj, 2.5f)
        assertEquals(1.0f, AdjustmentTool.AMBIENCE.getValue(adj), 0.001f)

        adj = AdjustmentTool.CLARITY.updateValue(adj, -0.5f)
        assertEquals(0.0f, AdjustmentTool.CLARITY.getValue(adj), 0.001f)
    }

    @Test
    fun studioFilter_hasEightGenreSectionsWithFiveFiltersEach() {
        val sections = FilterCategory.genreSections
        assertEquals(8, sections.size)

        sections.forEach { section ->
            val count = StudioFilter.entries.count { it.category == section }
            assertEquals("Section ${section.label} must contain exactly 5 filters", 5, count)
        }
        assertEquals(41, StudioFilter.entries.size)
    }

    @Test
    fun processPixels_newVintageAndSilverPresetsApplyCleanly() {
        val w = 8
        val h = 8
        val original = IntArray(w * h) { idx ->
            val x = idx % w
            argb(80 + x * 15, 110, 140)
        }

        val silver = original.copyOf()
        PhotoEnhancerProcessor.processPixels(
            silver, w, h,
            PhotoEditState(filter = StudioFilter.SILVER_FILM, filterIntensity = 1f)
        )
        val centerSilver = silver[(h / 2) * w + (w / 2)]
        assertEquals(red(centerSilver), green(centerSilver))
        assertEquals(green(centerSilver), blue(centerSilver))

        val darkAcademia = original.copyOf()
        PhotoEnhancerProcessor.processPixels(
            darkAcademia, w, h,
            PhotoEditState(filter = StudioFilter.DARK_ACADEMIA, filterIntensity = 1f)
        )
        assertFalse(original.contentEquals(darkAcademia))
    }
}
