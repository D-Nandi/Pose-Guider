package com.poseguider.app.data.poses

import androidx.annotation.DrawableRes
import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.domain.model.PoseGuide

/**
 * Pairs a [PoseGuide] with its card illustration and silhouette outline drawables
 * so each pose is defined in a single place.
 */
data class PoseCatalogEntry(
    val guide: PoseGuide,
    @DrawableRes val cardRes: Int,
    @DrawableRes val silhouetteRes: Int
)

internal val DefaultStandingLandmarks = listOf(
    LandmarkPoint(0, "NOSE", 0.50f, 0.22f),
    LandmarkPoint(11, "LEFT_SHOULDER", 0.57f, 0.34f),
    LandmarkPoint(12, "RIGHT_SHOULDER", 0.43f, 0.34f),
    LandmarkPoint(13, "LEFT_ELBOW", 0.60f, 0.48f),
    LandmarkPoint(14, "RIGHT_ELBOW", 0.40f, 0.48f),
    LandmarkPoint(15, "LEFT_WRIST", 0.58f, 0.60f),
    LandmarkPoint(16, "RIGHT_WRIST", 0.42f, 0.60f),
    LandmarkPoint(23, "LEFT_HIP", 0.54f, 0.56f),
    LandmarkPoint(24, "RIGHT_HIP", 0.46f, 0.56f),
    LandmarkPoint(25, "LEFT_KNEE", 0.54f, 0.74f),
    LandmarkPoint(26, "RIGHT_KNEE", 0.46f, 0.74f),
    LandmarkPoint(27, "LEFT_ANKLE", 0.55f, 0.90f),
    LandmarkPoint(28, "RIGHT_ANKLE", 0.45f, 0.90f)
)

internal val DefaultSittingLandmarks = listOf(
    LandmarkPoint(0, "NOSE", 0.48f, 0.30f),
    LandmarkPoint(11, "LEFT_SHOULDER", 0.58f, 0.42f),
    LandmarkPoint(12, "RIGHT_SHOULDER", 0.38f, 0.42f),
    LandmarkPoint(13, "LEFT_ELBOW", 0.62f, 0.56f),
    LandmarkPoint(14, "RIGHT_ELBOW", 0.34f, 0.54f),
    LandmarkPoint(15, "LEFT_WRIST", 0.54f, 0.64f),
    LandmarkPoint(16, "RIGHT_WRIST", 0.44f, 0.40f),
    LandmarkPoint(23, "LEFT_HIP", 0.55f, 0.68f),
    LandmarkPoint(24, "RIGHT_HIP", 0.40f, 0.68f)
)

internal fun poseEntry(
    id: String,
    title: String,
    category: String,
    framingHint: String,
    landmarks: List<LandmarkPoint>,
    @DrawableRes cardRes: Int,
    @DrawableRes silhouetteRes: Int
): PoseCatalogEntry = PoseCatalogEntry(
    guide = PoseGuide(
        id = id,
        title = title,
        category = category,
        framingHint = framingHint,
        aspectRatio = "9:16",
        landmarks = landmarks
    ),
    cardRes = cardRes,
    silhouetteRes = silhouetteRes
)
