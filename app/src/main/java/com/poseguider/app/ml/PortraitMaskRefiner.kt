package com.poseguider.app.ml

import kotlin.math.abs

/**
 * Refines coarse MediaPipe person segmentation masks for Portrait Mode:
 * 1. Validates person presence (coverage bounds & peak confidence) so absent subjects restore sharp preview.
 * 2. Suppresses isolated background speckles (3x3 morphological consensus).
 * 3. Fills small interior holes inside the torso/clothing.
 * 4. Applies motion-adaptive temporal EMA smoothing on live streams to eliminate flickering without ghosting.
 * 5. Outputs compact 8-bit alpha bytes for zero-allocation GPU upload or bilinear CPU compositing.
 */
class PortraitMaskRefiner {

    private var prevMask: FloatArray? = null
    private var prevWidth: Int = 0
    private var prevHeight: Int = 0
    private var scratchClean: FloatArray? = null
    private var byteBuffer: ByteArray? = null

    data class RefinedLiveMask(
        val alphaBytes: ByteArray,
        val width: Int,
        val height: Int,
        val foregroundFraction: Float
    )

    /**
     * Resets temporal history (call on camera flip, mode switch, aspect ratio change, or subject loss).
     */
    fun resetTemporalState() {
        prevMask = null
        prevWidth = 0
        prevHeight = 0
    }

    /**
     * Refines a live stream segmentation mask with morphological cleanup and temporal EMA.
     * Returns null if no reliable person mask is detected.
     */
    fun refineLiveMask(
        rawMask: FloatArray,
        width: Int,
        height: Int,
        hasPoseLandmarks: Boolean
    ): RefinedLiveMask? {
        if (width <= 2 || height <= 2 || rawMask.size < width * height) {
            resetTemporalState()
            return null
        }

        if (!isValidSubjectMask(rawMask, width * height, hasPoseLandmarks)) {
            resetTemporalState()
            return null
        }

        val total = width * height
        val clean = ensureFloatArray(scratchClean, total).also { scratchClean = it }
        morphologicalClean(rawMask, clean, width, height)

        val prev = if (prevWidth == width && prevHeight == height && prevMask?.size == total) {
            prevMask
        } else {
            null
        }

        val outHistory = prev ?: FloatArray(total)
        val outBytes = ensureByteArray(byteBuffer, total).also { byteBuffer = it }

        var fgCount = 0
        if (prev == null) {
            for (i in 0 until total) {
                val c = clean[i].coerceIn(0f, 1f)
                outHistory[i] = c
                if (c >= 0.45f) fgCount++
                outBytes[i] = confidenceToAlphaByte(c)
            }
        } else {
            for (i in 0 until total) {
                val curr = clean[i].coerceIn(0f, 1f)
                val old = prev[i]
                val delta = abs(curr - old)
                // Fast response on real motion; heavy damping on subtle jitter
                val alpha = if (delta > 0.35f) 0.68f else 0.30f
                val smoothed = old + alpha * (curr - old)
                outHistory[i] = smoothed
                if (smoothed >= 0.45f) fgCount++
                outBytes[i] = confidenceToAlphaByte(smoothed)
            }
        }

        prevMask = outHistory
        prevWidth = width
        prevHeight = height

        val fgFraction = fgCount.toFloat() / total.toFloat()
        if (fgFraction < MIN_FOREGROUND_FRACTION || fgFraction > MAX_FOREGROUND_FRACTION) {
            resetTemporalState()
            return null
        }

        return RefinedLiveMask(
            alphaBytes = outBytes,
            width = width,
            height = height,
            foregroundFraction = fgFraction
        )
    }

    /**
     * Refines a static image segmentation mask (no temporal history).
     * Returns null if no reliable person mask is detected.
     */
    fun refineStaticMask(
        rawMask: FloatArray,
        width: Int,
        height: Int,
        hasPoseLandmarks: Boolean
    ): FloatArray? {
        val total = width * height
        if (width <= 2 || height <= 2 || rawMask.size < total) return null
        if (!isValidSubjectMask(rawMask, total, hasPoseLandmarks)) return null

        val cleaned = FloatArray(total)
        morphologicalClean(rawMask, cleaned, width, height)

        var fgCount = 0
        for (i in 0 until total) {
            if (cleaned[i] >= 0.45f) fgCount++
        }
        val fgFraction = fgCount.toFloat() / total.toFloat()
        if (fgFraction < MIN_FOREGROUND_FRACTION || fgFraction > MAX_FOREGROUND_FRACTION) {
            return null
        }
        return cleaned
    }

    private fun isValidSubjectMask(
        rawMask: FloatArray,
        total: Int,
        hasPoseLandmarks: Boolean
    ): Boolean {
        var peak = 0f
        var strongCount = 0
        // Sample every 2nd pixel for fast validation
        val step = if (total > 16384) 2 else 1
        var sampled = 0
        var i = 0
        while (i < total) {
            val v = rawMask[i]
            if (v > peak) peak = v
            if (v >= 0.50f) strongCount++
            sampled++
            i += step
        }

        val minPeak = if (hasPoseLandmarks) 0.45f else 0.62f
        if (peak < minPeak) return false

        val strongFraction = strongCount.toFloat() / sampled.coerceAtLeast(1).toFloat()
        val minFrac = if (hasPoseLandmarks) 0.012f else 0.03f
        return strongFraction in minFrac..MAX_FOREGROUND_FRACTION
    }

    /**
     * Single-pass 3x3 morphological cleanup:
     * - Removes isolated false-positive specks in the background.
     * - Fills small holes inside confident foreground regions.
     * - Preserves original edge values in transition bands to avoid over-blurring hair/clothing.
     */
    private fun morphologicalClean(
        src: FloatArray,
        dst: FloatArray,
        w: Int,
        h: Int
    ) {
        // Copy border rows/cols directly
        for (x in 0 until w) {
            dst[x] = src[x].coerceIn(0f, 1f)
            dst[(h - 1) * w + x] = src[(h - 1) * w + x].coerceIn(0f, 1f)
        }
        for (y in 0 until h) {
            dst[y * w] = src[y * w].coerceIn(0f, 1f)
            dst[y * w + (w - 1)] = src[y * w + (w - 1)].coerceIn(0f, 1f)
        }

        for (y in 1 until h - 1) {
            val row = y * w
            val rowAbove = row - w
            val rowBelow = row + w
            for (x in 1 until w - 1) {
                val c = src[row + x].coerceIn(0f, 1f)

                val n0 = src[rowAbove + x - 1]
                val n1 = src[rowAbove + x]
                val n2 = src[rowAbove + x + 1]
                val n3 = src[row + x - 1]
                val n4 = src[row + x + 1]
                val n5 = src[rowBelow + x - 1]
                val n6 = src[rowBelow + x]
                val n7 = src[rowBelow + x + 1]

                var fgNeighbors = 0
                var strongFgNeighbors = 0
                if (n0 >= 0.50f) fgNeighbors++
                if (n1 >= 0.50f) fgNeighbors++
                if (n2 >= 0.50f) fgNeighbors++
                if (n3 >= 0.50f) fgNeighbors++
                if (n4 >= 0.50f) fgNeighbors++
                if (n5 >= 0.50f) fgNeighbors++
                if (n6 >= 0.50f) fgNeighbors++
                if (n7 >= 0.50f) fgNeighbors++

                if (n0 >= 0.65f) strongFgNeighbors++
                if (n1 >= 0.65f) strongFgNeighbors++
                if (n2 >= 0.65f) strongFgNeighbors++
                if (n3 >= 0.65f) strongFgNeighbors++
                if (n4 >= 0.65f) strongFgNeighbors++
                if (n5 >= 0.65f) strongFgNeighbors++
                if (n6 >= 0.65f) strongFgNeighbors++
                if (n7 >= 0.65f) strongFgNeighbors++

                dst[row + x] = when {
                    // Isolated foreground noise in background
                    c > 0.30f && fgNeighbors <= 1 -> c * 0.25f
                    // Interior hole inside solid foreground
                    c < 0.55f && strongFgNeighbors >= 6 -> {
                        val avg = (n0 + n1 + n2 + n3 + n4 + n5 + n6 + n7) * 0.125f
                        maxOf(c, avg * 0.92f)
                    }
                    else -> c
                }
            }
        }
    }

    private fun ensureFloatArray(existing: FloatArray?, size: Int): FloatArray {
        return if (existing != null && existing.size == size) existing else FloatArray(size)
    }

    private fun ensureByteArray(existing: ByteArray?, size: Int): ByteArray {
        return if (existing != null && existing.size == size) existing else ByteArray(size)
    }

    companion object {
        private const val MIN_FOREGROUND_FRACTION = 0.012f
        private const val MAX_FOREGROUND_FRACTION = 0.96f

        /**
         * Maps confidence [0..1] to smoothstep alpha [0..255] using a balanced ramp
         * that keeps foreground opaque while preserving soft feathering for GPU/CPU edge refinement.
         */
        fun confidenceToAlphaByte(conf: Float): Byte {
            val t = ((conf - 0.22f) / 0.42f).coerceIn(0f, 1f)
            val smooth = t * t * (3f - 2f * t)
            return (smooth * 255f + 0.5f).toInt().coerceIn(0, 255).toByte()
        }

        /**
         * Bilinearly samples a refined float mask at normalized coordinates [0..1].
         */
        fun sampleBilinear(mask: FloatArray, mw: Int, mh: Int, normX: Float, normY: Float): Float {
            val fx = (normX.coerceIn(0f, 1f)) * (mw - 1)
            val fy = (normY.coerceIn(0f, 1f)) * (mh - 1)
            val x0 = fx.toInt().coerceIn(0, mw - 1)
            val y0 = fy.toInt().coerceIn(0, mh - 1)
            val x1 = (x0 + 1).coerceIn(0, mw - 1)
            val y1 = (y0 + 1).coerceIn(0, mh - 1)
            val wx = fx - x0
            val wy = fy - y0

            val c00 = mask[y0 * mw + x0]
            val c10 = mask[y0 * mw + x1]
            val c01 = mask[y1 * mw + x0]
            val c11 = mask[y1 * mw + x1]

            val c0 = c00 + (c10 - c00) * wx
            val c1 = c01 + (c11 - c01) * wx
            return c0 + (c1 - c0) * wy
        }
    }
}
