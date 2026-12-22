package com.poseguider.app.data.poses

import androidx.annotation.DrawableRes
import com.poseguider.app.R
import com.poseguider.app.domain.model.PoseGuide

/**
 * Central pose catalog unifying all sections (Men, Women, Couples & BFF, Crew & Squad)
 * and providing single-source lookups for card and silhouette drawables.
 */
object PoseCatalog {

    val menEntries: List<PoseCatalogEntry> = MenPosesCatalog.entries
    val womenEntries: List<PoseCatalogEntry> = WomenPosesCatalog.entries
    val couplesEntries: List<PoseCatalogEntry> = CouplesPosesCatalog.entries
    val crewEntries: List<PoseCatalogEntry> = CrewPosesCatalog.entries

    val allEntries: List<PoseCatalogEntry> =
        menEntries + womenEntries + couplesEntries + crewEntries

    val menPoses: List<PoseGuide> = menEntries.map { it.guide }
    val womenPoses: List<PoseGuide> = womenEntries.map { it.guide }
    val couplesPoses: List<PoseGuide> = couplesEntries.map { it.guide }
    val crewPoses: List<PoseGuide> = crewEntries.map { it.guide }

    private val entriesById: Map<String, PoseCatalogEntry> =
        allEntries.associateBy { it.guide.id }

    @DrawableRes
    fun cardDrawableFor(poseId: String): Int =
        entriesById[poseId]?.cardRes ?: R.drawable.card_street_mid_stride

    @DrawableRes
    fun silhouetteDrawableFor(poseId: String?): Int =
        poseId?.let { entriesById[it]?.silhouetteRes } ?: R.drawable.silhouette_street_mid_stride

    fun findPoseById(poseId: String): PoseGuide? =
        entriesById[poseId]?.guide
}
