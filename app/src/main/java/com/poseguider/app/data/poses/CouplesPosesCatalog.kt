package com.poseguider.app.data.poses

import com.poseguider.app.R

/**
 * Curated Couple & BFF poses grouped by photoshoot location.
 */
object CouplesPosesCatalog {

    val entries: List<PoseCatalogEntry> = listOf(
        // Café
        poseEntry("g_cafe_mug_peek", "Over-the-Mug Peek", "Café", "✨ Sit close side-by-side, peek over mug rims at lens", DefaultSittingLandmarks, R.drawable.card_g_cafe_mug_peek, R.drawable.silhouette_g_cafe_mug_peek),
        poseEntry("g_cafe_pastry_candid", "Shared Pastry Candid", "Café", "✨ Lean slightly toward center, look at each other & laugh", DefaultSittingLandmarks, R.drawable.card_g_cafe_pastry_candid, R.drawable.silhouette_g_cafe_pastry_candid),
        // Beach
        poseEntry("g_beach_back_hug", "Sunset Back-Hug", "Beach", "✨ Stand facing sunset, wrap arms softly from behind", DefaultStandingLandmarks, R.drawable.card_g_beach_back_hug, R.drawable.silhouette_g_beach_back_hug),
        poseEntry("g_beach_lift_spin", "Shoreline Lift & Spin", "Beach", "✨ Hold securely around waist, lift slightly mid-spin", DefaultStandingLandmarks, R.drawable.card_g_beach_lift_spin, R.drawable.silhouette_g_beach_lift_spin),
        // Street
        poseEntry("g_street_crosswalk", "Crosswalk Hand-in-Hand", "Street", "✨ Walk briskly mid-stride, hold hands naturally", DefaultStandingLandmarks, R.drawable.card_g_street_crosswalk, R.drawable.silhouette_g_street_crosswalk),
        poseEntry("g_street_alley_lean", "Alley Wall Lean", "Street", "✨ One leans flat on wall, partner steps in close", DefaultStandingLandmarks, R.drawable.card_g_street_alley_lean, R.drawable.silhouette_g_street_alley_lean),
        // Nature
        poseEntry("g_nature_piggyback", "Piggyback Laugh", "Nature", "✨ Hold thighs securely, lean slightly forward & laugh", DefaultStandingLandmarks, R.drawable.card_g_nature_piggyback, R.drawable.silhouette_g_nature_piggyback),
        // Night
        poseEntry("g_neon_side_by_side", "Neon Sign Side-by-Side", "Night", "✨ Stand shoulder-to-shoulder, let neon rim-light faces", DefaultStandingLandmarks, R.drawable.card_g_neon_side_by_side, R.drawable.silhouette_g_neon_side_by_side)
    )
}
