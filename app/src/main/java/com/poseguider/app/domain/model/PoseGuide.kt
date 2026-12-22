package com.poseguider.app.domain.model

/**
 * Domain model representing a pose silhouette guide.
 */
data class PoseGuide(
    val id: String,
    val title: String,
    val category: String, // "solo", "couples", "group", "cafe", "outdoor"
    val framingHint: String,
    val aspectRatio: String = "9:16",
    val landmarks: List<LandmarkPoint> = emptyList(),
    val vectorSvgPath: String = "",
    val referenceImagePath: String? = null,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
