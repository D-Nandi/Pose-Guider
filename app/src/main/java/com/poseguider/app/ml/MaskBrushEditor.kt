package com.poseguider.app.ml

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin helper for interactive Brush / Remove mask editing on uploaded reference images.
 * Handles ContentScale.Fit coordinate mapping, initial mask resampling, and smooth interpolated
 * circular brush/eraser strokes.
 */
object MaskBrushEditor {

    data class FitRect(
        val left: Float,
        val top: Float,
        val width: Float,
        val height: Float
    )

    data class NormPoint(val x: Float, val y: Float)

    /**
     * Computes the actual rendered rectangle of an image inside a container using ContentScale.Fit.
     */
    fun computeFitRect(
        containerWidth: Float,
        containerHeight: Float,
        imageWidth: Int,
        imageHeight: Int
    ): FitRect {
        if (containerWidth <= 0f || containerHeight <= 0f || imageWidth <= 0 || imageHeight <= 0) {
            return FitRect(0f, 0f, 0f, 0f)
        }
        val scale = min(containerWidth / imageWidth.toFloat(), containerHeight / imageHeight.toFloat())
        val drawnW = imageWidth * scale
        val drawnH = imageHeight * scale
        val left = (containerWidth - drawnW) * 0.5f
        val top = (containerHeight - drawnH) * 0.5f
        return FitRect(left, top, drawnW, drawnH)
    }

    /**
     * Maps container pixel coordinates to normalized [0..1] image coordinates inside [FitRect].
     * Returns null if the point is far outside the drawn image bounds.
     */
    fun containerToImageNorm(
        touchX: Float,
        touchY: Float,
        fitRect: FitRect
    ): NormPoint? {
        if (fitRect.width <= 0f || fitRect.height <= 0f) return null
        val nx = (touchX - fitRect.left) / fitRect.width
        val ny = (touchY - fitRect.top) / fitRect.height
        if (nx < -0.05f || nx > 1.05f || ny < -0.05f || ny > 1.05f) return null
        return NormPoint(nx.coerceIn(0f, 1f), ny.coerceIn(0f, 1f))
    }

    /**
     * Resamples a source mask (or creates an all-included 1.0f mask when null) to [targetW] x [targetH].
     */
    fun createEditableMask(
        sourceMask: FloatArray?,
        srcW: Int,
        srcH: Int,
        targetW: Int,
        targetH: Int
    ): FloatArray {
        val total = targetW * targetH
        if (sourceMask == null || srcW <= 0 || srcH <= 0) {
            return FloatArray(total) { 1.0f }
        }
        val out = FloatArray(total)
        val invW = 1f / (targetW - 1).coerceAtLeast(1)
        val invH = 1f / (targetH - 1).coerceAtLeast(1)
        for (y in 0 until targetH) {
            val ny = y * invH
            val row = y * targetW
            for (x in 0 until targetW) {
                out[row + x] = PortraitMaskRefiner.sampleBilinear(sourceMask, srcW, srcH, x * invW, ny)
                    .coerceIn(0f, 1f)
            }
        }
        return out
    }

    /**
     * Paints a smooth circular stroke along the segment from [startNorm] to [endNorm] on [mask].
     *
     * @param radiusNorm Brush radius relative to min(maskWidth, maskHeight) in [0.01..0.25].
     * @param isBrush True to add/include subject (1.0f); false to remove/erase (0.0f).
     */
    fun paintStrokeSegment(
        mask: FloatArray,
        maskW: Int,
        maskH: Int,
        startNorm: NormPoint,
        endNorm: NormPoint,
        radiusNorm: Float,
        isBrush: Boolean
    ) {
        if (maskW <= 0 || maskH <= 0 || mask.size < maskW * maskH) return
        val radiusPx = (radiusNorm.coerceIn(0.01f, 0.25f) * min(maskW, maskH).toFloat()).coerceAtLeast(1.5f)
        val x0 = startNorm.x * (maskW - 1)
        val y0 = startNorm.y * (maskH - 1)
        val x1 = endNorm.x * (maskW - 1)
        val y1 = endNorm.y * (maskH - 1)

        val dist = hypot((x1 - x0).toDouble(), (y1 - y0).toDouble()).toFloat()
        val stepPx = max(1f, radiusPx * 0.35f)
        val steps = max(1, (dist / stepPx).roundToInt())
        val rInt = (radiusPx + 1f).toInt()
        val targetVal = if (isBrush) 1.0f else 0.0f

        for (s in 0..steps) {
            val t = if (steps == 0) 1f else s.toFloat() / steps.toFloat()
            val cx = x0 + (x1 - x0) * t
            val cy = y0 + (y1 - y0) * t

            val minX = (cx.toInt() - rInt).coerceIn(0, maskW - 1)
            val maxX = (cx.toInt() + rInt).coerceIn(0, maskW - 1)
            val minY = (cy.toInt() - rInt).coerceIn(0, maskH - 1)
            val maxY = (cy.toInt() + rInt).coerceIn(0, maskH - 1)

            for (y in minY..maxY) {
                val dy = y - cy
                val row = y * maskW
                for (x in minX..maxX) {
                    val dx = x - cx
                    val d = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    if (d <= radiusPx) {
                        // Soft feathered edge on outer 30% of brush radius
                        val falloff = ((radiusPx - d) / (radiusPx * 0.35f)).coerceIn(0f, 1f)
                        val idx = row + x
                        val current = mask[idx]
                        mask[idx] = if (isBrush) {
                            max(current, current + (targetVal - current) * falloff)
                        } else {
                            min(current, current + (targetVal - current) * falloff)
                        }
                    }
                }
            }
        }
    }
}
