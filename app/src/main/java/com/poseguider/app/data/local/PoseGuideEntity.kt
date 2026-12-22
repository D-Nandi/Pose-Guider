package com.poseguider.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.poseguider.app.domain.model.PoseGuide

@Entity(tableName = "pose_guides")
data class PoseGuideEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val framingHint: String,
    val aspectRatio: String,
    val landmarksJson: String,
    val vectorSvgPath: String,
    val referenceImagePath: String?,
    val isCustom: Boolean,
    val createdAt: Long
) {
    fun toDomain(): PoseGuide {
        return PoseGuide(
            id = id,
            title = title,
            category = category,
            framingHint = framingHint,
            aspectRatio = aspectRatio,
            landmarks = emptyList(), // Parsed from JSON in repository
            vectorSvgPath = vectorSvgPath,
            referenceImagePath = referenceImagePath,
            isCustom = isCustom,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(domain: PoseGuide, landmarksJson: String): PoseGuideEntity {
            return PoseGuideEntity(
                id = domain.id,
                title = domain.title,
                category = domain.category,
                framingHint = domain.framingHint,
                aspectRatio = domain.aspectRatio,
                landmarksJson = landmarksJson,
                vectorSvgPath = domain.vectorSvgPath,
                referenceImagePath = domain.referenceImagePath,
                isCustom = domain.isCustom,
                createdAt = domain.createdAt
            )
        }
    }
}
