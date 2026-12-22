package com.poseguider.app.domain.model

/**
 * Normalized 3D landmark point extracted by MediaPipe Pose Landmarker.
 * x, y, and z are normalized to [0.0, 1.0].
 * visibility is a confidence score in [0.0, 1.0].
 */
data class LandmarkPoint(
    val index: Int,
    val name: String = "",
    val x: Float,
    val y: Float,
    val z: Float = 0.0f,
    val visibility: Float = 1.0f
)
