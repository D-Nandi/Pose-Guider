package com.poseguider.app.data.poses

import com.poseguider.app.R

/**
 * Curated Crew & Squad poses grouped by photoshoot location.
 */
object CrewPosesCatalog {

    val entries: List<PoseCatalogEntry> = listOf(
        // Street
        poseEntry("g_street_flash_walk", "Paparazzi Flash Walk", "Street", "✨ Link arms walking forward, laugh & move naturally", DefaultStandingLandmarks, R.drawable.card_g_street_flash_walk, R.drawable.silhouette_g_street_flash_walk),
        poseEntry("s_street_v_stride", "V-Formation Stride", "Street", "✨ Put one person slightly ahead, stagger others in V-shape", DefaultStandingLandmarks, R.drawable.card_s_street_v_stride, R.drawable.silhouette_s_street_v_stride),
        poseEntry("s_street_crosswalk_album", "Crosswalk Album Cover", "Street", "✨ Space evenly single-file, capture mid-stride steps", DefaultStandingLandmarks, R.drawable.card_s_street_crosswalk_album, R.drawable.silhouette_s_street_crosswalk_album),
        // Stairs
        poseEntry("g_stairs_stagger", "Staircase Stagger", "Stairs", "✨ Stagger heights on steps, form a loose triangle", DefaultStandingLandmarks, R.drawable.card_g_stairs_stagger, R.drawable.silhouette_g_stairs_stagger),
        poseEntry("s_stairs_pyramid", "Layered Step Pyramid", "Stairs", "✨ Seat two on lower steps, stand or crouch behind", DefaultSittingLandmarks, R.drawable.card_s_stairs_pyramid, R.drawable.silhouette_s_stairs_pyramid),
        poseEntry("s_stairs_railing_lean", "Railing Lean Crew", "Stairs", "✨ Line up along railing, stagger depth for dimension", DefaultStandingLandmarks, R.drawable.card_s_stairs_railing_lean, R.drawable.silhouette_s_stairs_railing_lean),
        // Beach
        poseEntry("g_beach_shoulder_line", "Sunset Shoulder Line", "Beach", "✨ Stand shoulder-to-shoulder, drape arms across shoulders", DefaultStandingLandmarks, R.drawable.card_g_beach_shoulder_line, R.drawable.silhouette_g_beach_shoulder_line),
        poseEntry("g_beach_blanket_circle", "Blanket Circle Top-Down", "Beach", "✨ Lie in a tight circle, bring heads near center", DefaultSittingLandmarks, R.drawable.card_g_beach_blanket_circle, R.drawable.silhouette_g_beach_blanket_circle),
        poseEntry("s_beach_jump_cheer", "Shoreline Jump Cheer", "Beach", "✨ Count down to jump together, throw arms up high", DefaultStandingLandmarks, R.drawable.card_s_beach_jump_cheer, R.drawable.silhouette_s_beach_jump_cheer),
        poseEntry("s_beach_bonfire_sit", "Bonfire Circle Sit", "Beach", "✨ Sit in a tight semi-circle, lean inward toward group", DefaultSittingLandmarks, R.drawable.card_s_beach_bonfire_sit, R.drawable.silhouette_s_beach_bonfire_sit),
        // Café
        poseEntry("g_cafe_menu_trio", "Menu Conceal Trio", "Café", "✨ Sit close in a row, hold menus at chin level", DefaultSittingLandmarks, R.drawable.card_g_cafe_menu_trio, R.drawable.silhouette_g_cafe_menu_trio),
        poseEntry("g_cafe_toast_clink", "Table Toast Clink", "Café", "✨ Lean slightly into center, clink glasses at eye level", DefaultSittingLandmarks, R.drawable.card_g_cafe_toast_clink, R.drawable.silhouette_g_cafe_toast_clink),
        poseEntry("s_cafe_cheers_overhead", "Squad Cheers Overhead", "Café", "✨ Lean shoulders toward table, raise drinks to center", DefaultSittingLandmarks, R.drawable.card_s_cafe_cheers_overhead, R.drawable.silhouette_s_cafe_cheers_overhead),
        poseEntry("s_cafe_booth_squeeze", "Booth Squeeze Candid", "Café", "✨ Squeeze tight in booth, wrap arms around shoulders", DefaultSittingLandmarks, R.drawable.card_s_cafe_booth_squeeze, R.drawable.silhouette_s_cafe_booth_squeeze),
        // Night & Indoor
        poseEntry("s_night_huddle", "Low-Angle Huddle Look-Down", "Night", "✨ Place camera low facing up, huddle heads in circle", DefaultStandingLandmarks, R.drawable.card_s_night_huddle, R.drawable.silhouette_s_night_huddle),
        poseEntry("s_night_rooftop", "Rooftop Cityline Stand", "Night", "✨ Frame city lights behind, mix leaning & standing", DefaultStandingLandmarks, R.drawable.card_s_night_rooftop, R.drawable.silhouette_s_night_rooftop),
        poseEntry("g_indoor_couch_pile", "Couch Pile-On", "Indoor", "✨ Cluster toward sofa center, lean elbows on cushions", DefaultSittingLandmarks, R.drawable.card_g_indoor_couch_pile, R.drawable.silhouette_g_indoor_couch_pile),
        // Nature
        poseEntry("g_nature_lookout", "Lookout Horizon Crew", "Nature", "✨ Frame scenic view behind, lean in close together", DefaultStandingLandmarks, R.drawable.card_g_nature_lookout, R.drawable.silhouette_g_nature_lookout),
        poseEntry("s_car_trunk_sit", "Car Trunk Road-Trip Sit", "Nature", "✨ Open trunk & sit close, dangle legs over edge", DefaultSittingLandmarks, R.drawable.card_s_car_trunk_sit, R.drawable.silhouette_s_car_trunk_sit),
        poseEntry("s_meadow_walk", "Meadow Walk Arm-in-Arm", "Nature", "✨ Link arms side-by-side, glance back over shoulders", DefaultStandingLandmarks, R.drawable.card_s_meadow_walk, R.drawable.silhouette_s_meadow_walk)
    )
}
