package com.poseguider.app.data.poses

import com.poseguider.app.R

/**
 * Curated Women's Solo Lookbook poses grouped by photoshoot location.
 */
object WomenPosesCatalog {

    private val cafePoses = listOf(
        poseEntry("w_cafe_waiting", "The Waiting Candid", "Café", "✨ Sit sideways at table, look softly out the window", DefaultSittingLandmarks, R.drawable.card_w_cafe_waiting, R.drawable.silhouette_w_cafe_waiting),
        poseEntry("w_cafe_iced_sip", "Soft Iced Sip", "Café", "✨ Lift cup near face, tilt head slightly with soft smile", DefaultSittingLandmarks, R.drawable.card_w_cafe_iced_sip, R.drawable.silhouette_w_cafe_iced_sip),
        poseEntry("w_cafe_menu_chin", "Menu Chin Cup", "Café", "✨ Rest elbows on table, cup chin softly, look at menu", DefaultSittingLandmarks, R.drawable.card_w_cafe_menu_chin, R.drawable.silhouette_w_cafe_menu_chin),
        poseEntry("w_cafe_terrace_cross", "Terrace Cross-Leg", "Café", "✨ Keep fingers soft near cheek, angle torso 3/4 & cross legs cleanly", DefaultSittingLandmarks, R.drawable.card_w_cafe_terrace_cross, R.drawable.silhouette_w_cafe_terrace_cross),
        poseEntry("w_cafe_window_stool", "Window Barstool Sit", "Café", "✨ Cup warm mug in both hands, gaze gently out window & hook heel", DefaultSittingLandmarks, R.drawable.card_w_cafe_window_stool, R.drawable.silhouette_w_cafe_window_stool),
        poseEntry("w_cafe_pastry_fork", "Pastry Fork Candid", "Café", "✨ Catch natural laugh off-camera & hold dessert fork lightly by plate", DefaultSittingLandmarks, R.drawable.card_w_cafe_pastry_fork, R.drawable.silhouette_w_cafe_pastry_fork),
        poseEntry("w_cafe_over_rim", "Over-Rim Latte Gaze", "Café", "✨ Wrap both hands around mug, relax shoulders & look over cup rim", DefaultSittingLandmarks, R.drawable.card_w_cafe_over_rim, R.drawable.silhouette_w_cafe_over_rim),
        poseEntry("w_cafe_sunglasses_lounge", "Sunglasses Lounge Sit", "Café", "✨ Perch sunglasses on head, drape arm on chair back & cross ankles", DefaultSittingLandmarks, R.drawable.card_w_cafe_sunglasses_lounge, R.drawable.silhouette_w_cafe_sunglasses_lounge),
        poseEntry("w_cafe_door_takeaway", "Café Door Takeaway", "Café", "✨ Glance back over shoulder, hold iced cup naturally & step out doorway", DefaultStandingLandmarks, R.drawable.card_w_cafe_door_takeaway, R.drawable.silhouette_w_cafe_door_takeaway),
        poseEntry("w_cafe_corner_booth", "Corner Booth Relax", "Café", "✨ Drape arm on booth back, angle knees cleanly to side & rest hand", DefaultSittingLandmarks, R.drawable.card_w_cafe_corner_booth, R.drawable.silhouette_w_cafe_corner_booth)
    )

    private val streetPoses = listOf(
        poseEntry("w_street_motion_walk", "Motion Walk Flow", "Street", "✨ Walk briskly mid-stride, let skirt and hair flow", DefaultStandingLandmarks, R.drawable.card_w_street_motion_walk, R.drawable.silhouette_w_street_motion_walk),
        poseEntry("w_street_crosswalk", "Crosswalk Look-Back", "Street", "✨ Pause mid-stride on crosswalk, turn head over shoulder", DefaultStandingLandmarks, R.drawable.card_w_street_crosswalk, R.drawable.silhouette_w_street_crosswalk),
        poseEntry("w_street_wall_lean", "Architectural Wall Lean", "Street", "✨ Lean one shoulder on wall, cross ankles, hold bag strap", DefaultStandingLandmarks, R.drawable.card_w_street_wall_lean, R.drawable.silhouette_w_street_wall_lean),
        poseEntry("w_street_coffee_stride", "Iced Coffee Stride", "Street", "✨ Look softly aside & smile, hold coffee at waist height mid-stride", DefaultStandingLandmarks, R.drawable.card_w_street_coffee_stride, R.drawable.silhouette_w_street_coffee_stride),
        poseEntry("w_street_curb_sit", "Street Curb Sit", "Street", "✨ Tuck hair lightly behind ear, angle knees sideways & stagger feet", DefaultSittingLandmarks, R.drawable.card_w_street_curb_sit, R.drawable.silhouette_w_street_curb_sit),
        poseEntry("w_street_sunglasses_peek", "Sunglasses Peek", "Street", "✨ Lower glasses for playful peek, angle shoulders 45° & shift weight", DefaultStandingLandmarks, R.drawable.card_w_street_sunglasses_peek, R.drawable.silhouette_w_street_sunglasses_peek),
        poseEntry("w_street_railing_shoulder", "Railing Over-Shoulder", "Street", "✨ Angle body 3/4 away, rest hand lightly on rail & turn chin back", DefaultStandingLandmarks, R.drawable.card_w_street_railing_shoulder, R.drawable.silhouette_w_street_railing_shoulder),
        poseEntry("w_street_boutique_gaze", "Boutique Window Gaze", "Street", "✨ Turn 45° toward window, hold bag strap lightly & step forward", DefaultStandingLandmarks, R.drawable.card_w_street_boutique_gaze, R.drawable.silhouette_w_street_boutique_gaze),
        poseEntry("w_street_plaza_trench", "Plaza Trench Stand", "Street", "✨ Tuck one hand in pocket, keep open elbow gap & step forward", DefaultStandingLandmarks, R.drawable.card_w_street_plaza_trench, R.drawable.silhouette_w_street_plaza_trench),
        poseEntry("w_street_alley_hair", "Alley Hair-Tuck Walk", "Street", "✨ Lift hand softly to hair while walking naturally down the alley", DefaultStandingLandmarks, R.drawable.card_w_street_alley_hair, R.drawable.silhouette_w_street_alley_hair)
    )

    private val carPoses = listOf(
        poseEntry("w_car_hood_fender_lean", "Hood Fender Lean", "Car", "✨ Brace one hand on hood, tuck hair softly & cross ankles forward", DefaultStandingLandmarks, R.drawable.card_w_car_hood_fender_lean, R.drawable.silhouette_w_car_hood_fender_lean),
        poseEntry("w_car_open_door_step", "Open Door Step-Out", "Car", "✨ Hold open door frame lightly, turn shoulders & step one foot ahead", DefaultSittingLandmarks, R.drawable.card_w_car_open_door_step, R.drawable.silhouette_w_car_open_door_step),
        poseEntry("w_car_passenger_window", "Passenger Window Chin", "Car", "✨ Fold forearms on window sill, rest chin on hand & relax shoulders", DefaultSittingLandmarks, R.drawable.card_w_car_passenger_window, R.drawable.silhouette_w_car_passenger_window),
        poseEntry("w_car_side_mirror_glance", "Side-Mirror Glance", "Car", "✨ Hold sunglasses near collarbone, angle torso & step back foot lightly", DefaultStandingLandmarks, R.drawable.card_w_car_side_mirror_glance, R.drawable.silhouette_w_car_side_mirror_glance),
        poseEntry("w_car_trunk_sit", "Trunk Road-Trip Sit", "Car", "✨ Angle bent knees to one side, hold iced drink & brace other palm", DefaultSittingLandmarks, R.drawable.card_w_car_trunk_sit, R.drawable.silhouette_w_car_trunk_sit),
        poseEntry("w_car_door_frame_stand", "Door Frame Stand", "Car", "✨ Rest forearm atop open door, tuck free hand & shift weight back", DefaultStandingLandmarks, R.drawable.card_w_car_door_frame_stand, R.drawable.silhouette_w_car_door_frame_stand),
        poseEntry("w_car_backseat_sunset", "Backseat Sunset Gaze", "Car", "✨ Catch golden sunset on cheek, lift hand near hair & lean back softly", DefaultSittingLandmarks, R.drawable.card_w_car_backseat_sunset, R.drawable.silhouette_w_car_backseat_sunset),
        poseEntry("w_car_driver_candid", "Driver Seat Candid", "Car", "✨ Rest hand lightly on wheel, turn head with laugh & keep torso open", DefaultSittingLandmarks, R.drawable.card_w_car_driver_candid, R.drawable.silhouette_w_car_driver_candid),
        poseEntry("w_car_walk_away_glance", "Walk-Away Glance", "Car", "✨ Look back over shoulder, hold keys loosely & keep natural stride", DefaultStandingLandmarks, R.drawable.card_w_car_walk_away_glance, R.drawable.silhouette_w_car_walk_away_glance),
        poseEntry("w_car_classic_bumper_sit", "Classic Bumper Sit", "Car", "✨ Lean slightly on back palm, angle knees sideways & cross ankles", DefaultSittingLandmarks, R.drawable.card_w_car_classic_bumper_sit, R.drawable.silhouette_w_car_classic_bumper_sit)
    )

    private val stairsPoses = listOf(
        poseEntry("w_stairs_cascading_sit", "Cascading Step Sit", "Stairs", "✨ Sweep legs to one side, stagger feet on lower steps", DefaultSittingLandmarks, R.drawable.card_w_stairs_cascading_sit, R.drawable.silhouette_w_stairs_cascading_sit),
        poseEntry("w_stairs_descent", "Mid-Stride Descent", "Stairs", "✨ Capture mid-step walking down, touch railing lightly", DefaultStandingLandmarks, R.drawable.card_w_stairs_descent, R.drawable.silhouette_w_stairs_descent),
        poseEntry("w_stairs_over_shoulder_ascend", "Over-Shoulder Ascend", "Stairs", "✨ Hold bag strap lightly, step gracefully up & glance over shoulder", DefaultStandingLandmarks, R.drawable.card_w_stairs_over_shoulder_ascend, R.drawable.silhouette_w_stairs_over_shoulder_ascend),
        poseEntry("w_stairs_banister_chin", "Banister Chin Rest", "Stairs", "✨ Fold forearms on banister, rest chin softly & keep stance sideways", DefaultStandingLandmarks, R.drawable.card_w_stairs_banister_chin, R.drawable.silhouette_w_stairs_banister_chin),
        poseEntry("w_stairs_chin_cup_sit", "Chin-Cup Step Sit", "Stairs", "✨ Cup chin softly in palm, angle knees sideways & brace free palm", DefaultSittingLandmarks, R.drawable.card_w_stairs_chin_cup_sit, R.drawable.silhouette_w_stairs_chin_cup_sit),
        poseEntry("w_stairs_spiral_sweep", "Spiral Stair Sweep", "Stairs", "✨ Glide hand on curved rail, let skirt drape & stagger feet along curve", DefaultStandingLandmarks, R.drawable.card_w_stairs_spiral_sweep, R.drawable.silhouette_w_stairs_spiral_sweep),
        poseEntry("w_stairs_high_angle_lookup", "High-Angle Look-Up", "Stairs", "✨ Tilt chin toward high lens, brush hair behind ear & angle stance", DefaultStandingLandmarks, R.drawable.card_w_stairs_high_angle_lookup, R.drawable.silhouette_w_stairs_high_angle_lookup),
        poseEntry("w_stairs_profile_pause", "Profile Step Pause", "Stairs", "✨ Turn 90° clean side profile, step one stair up & touch railing", DefaultStandingLandmarks, R.drawable.card_w_stairs_profile_pause, R.drawable.silhouette_w_stairs_profile_pause),
        poseEntry("w_stairs_stoop_latte", "Stoop Iced Latte", "Stairs", "✨ Hold iced cup near knee, keep tote beside hip & stagger sneakers", DefaultSittingLandmarks, R.drawable.card_w_stairs_stoop_latte, R.drawable.silhouette_w_stairs_stoop_latte),
        poseEntry("w_stairs_grand_stride", "Grand Stair Stride", "Stairs", "✨ Walk straight toward lens, let blazer flow & catch downward step", DefaultStandingLandmarks, R.drawable.card_w_stairs_grand_stride, R.drawable.silhouette_w_stairs_grand_stride)
    )

    private val beachPoses = listOf(
        poseEntry("w_beach_walk_away", "Golden Hour Walk-Away", "Beach", "✨ Walk slowly toward waves, let wind catch hair & shirt", DefaultStandingLandmarks, R.drawable.card_w_beach_walk_away, R.drawable.silhouette_w_beach_walk_away),
        poseEntry("w_beach_sand_lounge", "Seated Sand Lounge", "Beach", "✨ Sit sideways on sand, rest forearm on knee, gaze out", DefaultSittingLandmarks, R.drawable.card_w_beach_sand_lounge, R.drawable.silhouette_w_beach_sand_lounge),
        poseEntry("w_beach_sun_shield", "Sun-Shield Hair Flip", "Beach", "✨ Raise one hand to shield sun, run fingers through hair", DefaultStandingLandmarks, R.drawable.card_w_beach_sun_shield, R.drawable.silhouette_w_beach_sun_shield)
    )

    private val naturePoses = listOf(
        poseEntry("w_nature_meadow_flow", "Meadow Flow Profile", "Nature", "✨ Turn 90° for clean profile, lift dress hem gently", DefaultStandingLandmarks, R.drawable.card_w_nature_meadow_flow, R.drawable.silhouette_w_nature_meadow_flow)
    )

    private val nightPoses = listOf(
        poseEntry("w_night_halo_glow", "Backlit Halo Glow", "Night", "✨ Place streetlamp behind hair, turn back over shoulder", DefaultStandingLandmarks, R.drawable.card_w_night_halo_glow, R.drawable.silhouette_w_night_halo_glow),
        poseEntry("w_night_prop_light", "Ambient Prop Light", "Night", "✨ Hold prop close to face to catch ambient city glow", DefaultStandingLandmarks, R.drawable.card_w_night_prop_light, R.drawable.silhouette_w_night_prop_light)
    )

    private val neonPoses = listOf(
        poseEntry("w_neon_over_shoulder", "Over-Shoulder Neon", "Neon", "✨ Face away from neon sign, turn head sharply to camera", DefaultStandingLandmarks, R.drawable.card_w_neon_over_shoulder, R.drawable.silhouette_w_neon_over_shoulder)
    )

    private val mirrorPoses = listOf(
        poseEntry("w_mirror_half_face", "Half-Face Mirror OOTD", "Mirror", "✨ Angle body slightly sideways, cover lower face with phone", DefaultStandingLandmarks, R.drawable.card_w_mirror_half_face, R.drawable.silhouette_w_mirror_half_face),
        poseEntry("w_mirror_floor_sit", "Seated Floor Mirror", "Mirror", "✨ Sit cross-legged on floor, lean back on one hand", DefaultSittingLandmarks, R.drawable.card_w_mirror_floor_sit, R.drawable.silhouette_w_mirror_floor_sit)
    )

    private val indoorPoses = listOf(
        poseEntry("w_indoor_window_light", "Window-Light Portrait", "Indoor", "✨ Stand 45° to window light, relax shoulders & neck", DefaultStandingLandmarks, R.drawable.card_w_indoor_window_light, R.drawable.silhouette_w_indoor_window_light),
        poseEntry("w_indoor_bed_lounge", "Bed Linen Lounge", "Indoor", "✨ Prop up on one elbow, keep legs & torso relaxed", DefaultSittingLandmarks, R.drawable.card_w_indoor_bed_lounge, R.drawable.silhouette_w_indoor_bed_lounge)
    )

    private val portraitPoses = listOf(
        poseEntry("w_portrait_chin_rest", "Soft Chin Rest", "Portrait", "✨ Rest chin on back of hand, keep fingers soft & curved", DefaultSittingLandmarks, R.drawable.card_w_portrait_chin_rest, R.drawable.silhouette_w_portrait_chin_rest),
        poseEntry("w_portrait_hands_hair", "Hands-in-Hair Frame", "Portrait", "✨ Frame face with both hands, touch hair at temples", DefaultSittingLandmarks, R.drawable.card_w_portrait_hands_hair, R.drawable.silhouette_w_portrait_hands_hair),
        poseEntry("w_portrait_profile_90", "90° Profile Silhouette", "Portrait", "✨ Turn 90° sideways to lens, lift chin slightly", DefaultStandingLandmarks, R.drawable.card_w_portrait_profile_90, R.drawable.silhouette_w_portrait_profile_90)
    )

    private val gymPoses = listOf(
        poseEntry("w_gym_mirror", "Over-Shoulder Gym Mirror", "Gym", "✨ Angle body 45° to mirror, glance back over shoulder", DefaultStandingLandmarks, R.drawable.card_w_gym_mirror, R.drawable.silhouette_w_gym_mirror),
        poseEntry("w_gym_bench", "Bench Squat Setup", "Gym", "✨ Keep spine tall & neutral, pull shoulders slightly back", DefaultSittingLandmarks, R.drawable.card_w_gym_bench, R.drawable.silhouette_w_gym_bench)
    )

    val entries: List<PoseCatalogEntry> =
        cafePoses +
        streetPoses +
        carPoses +
        stairsPoses +
        beachPoses +
        naturePoses +
        nightPoses +
        neonPoses +
        mirrorPoses +
        indoorPoses +
        portraitPoses +
        gymPoses
}
