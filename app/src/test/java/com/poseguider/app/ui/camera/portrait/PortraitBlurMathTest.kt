package com.poseguider.app.ui.camera.portrait

import com.poseguider.app.ui.camera.CameraFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortraitBlurMathTest {

    @Test
    fun computeFillCenterUvScale_cropsWideFrameHorizontally() {
        // 16:9 landscape-ish or 4:3 frame inside 9:16 portrait view
        val (sx, sy) = PortraitUvMath.computeFillCenterUvScale(
            frameWidth = 720,
            frameHeight = 960, // 3:4
            viewWidth = 1080,
            viewHeight = 1920 // 9:16
        )
        assertTrue(sx < 1f)
        assertEquals(1f, sy, 0.0001f)
        assertEquals(0.75f, sx, 0.001f)
    }

    @Test
    fun computeFillCenterUvScale_matchingAspect_returnsUnitScale() {
        val (sx, sy) = PortraitUvMath.computeFillCenterUvScale(720, 1280, 1080, 1920)
        assertEquals(1f, sx, 0.001f)
        assertEquals(1f, sy, 0.001f)
    }

    @Test
    fun toGlColorMatrix_convertsRowMajorToColumnMajorAndNormalizesOffset() {
        val mat3 = FloatArray(9)
        val off3 = FloatArray(3)
        assertFalse(PortraitUvMath.toGlColorMatrix(CameraFilter.ORIGINAL.matrixValues, mat3, off3))

        val hasFilter = PortraitUvMath.toGlColorMatrix(CameraFilter.KODAK_GOLD.matrixValues, mat3, off3)
        assertTrue(hasFilter)
        // Row 0 col 0 = 1.14f, Row 1 col 0 = 0.02f, Row 2 col 0 = -0.04f
        assertEquals(1.14f, mat3[0], 0.0001f)
        assertEquals(0.02f, mat3[1], 0.0001f)
        assertEquals(-0.04f, mat3[2], 0.0001f)
        // Offsets: 10/255, 4/255, -6/255
        assertEquals(10f / 255f, off3[0], 0.0001f)
        assertEquals(4f / 255f, off3[1], 0.0001f)
        assertEquals(-6f / 255f, off3[2], 0.0001f)
    }
}
