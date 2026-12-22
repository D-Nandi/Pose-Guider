package com.poseguider.app.ml

/**
 * Maps normalized ML coordinates [0.0, 1.0] to Compose Canvas pixel dimensions.
 * Crucially handles front-camera horizontal mirroring to ensure user postures align naturally.
 */
object CoordinateMapper {

    /**
     * Maps a normalized X coordinate to Canvas pixels.
     *
     * @param normX Normalized x coordinate in [0.0, 1.0]
     * @param canvasWidth Available canvas width in pixels
     * @param isFrontCamera True if front-facing selfie camera is active
     */
    fun mapX(normX: Float, canvasWidth: Float, isFrontCamera: Boolean): Float {
        val flippedX = if (isFrontCamera) 1.0f - normX else normX
        return flippedX * canvasWidth
    }

    /**
     * Maps a normalized Y coordinate to Canvas pixels.
     *
     * @param normY Normalized y coordinate in [0.0, 1.0]
     * @param canvasHeight Available canvas height in pixels
     */
    fun mapY(normY: Float, canvasHeight: Float): Float {
        return normY * canvasHeight
    }
}
