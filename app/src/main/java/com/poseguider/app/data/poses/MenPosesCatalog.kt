package com.poseguider.app.data.poses

import com.poseguider.app.R

/**
 * Curated Men's Solo Lookbook poses grouped by photoshoot location.
 */
object MenPosesCatalog {

    private val streetPoses = listOf(
        poseEntry("street_mid_stride", "Mid-Stride Runway Walk", "Street", "✨ Drape jacket over shoulder, step forward naturally", DefaultStandingLandmarks, R.drawable.card_street_mid_stride, R.drawable.silhouette_street_mid_stride),
        poseEntry("street_pole_lean", "Pole / Wall Lean", "Street", "✨ Lean casually against pole, hands in pockets, cross ankles", DefaultStandingLandmarks, R.drawable.card_street_pole_lean, R.drawable.silhouette_street_pole_lean),
        poseEntry("street_crosswalk_lookback", "Crosswalk Look-Back", "Street", "✨ Look back over shoulder, tuck one hand in pocket mid-stride", DefaultStandingLandmarks, R.drawable.card_street_crosswalk_lookback, R.drawable.silhouette_street_crosswalk_lookback),
        poseEntry("street_curbside_sit", "Curbside Sit", "Street", "✨ Rest arm on raised knee, extend front leg toward lens", DefaultSittingLandmarks, R.drawable.card_street_curbside_sit, R.drawable.silhouette_street_curbside_sit),
        poseEntry("street_coffee_walk", "Coffee Walk Candid", "Street", "✨ Lower chin with soft smile, hold iced cup at waist height", DefaultStandingLandmarks, R.drawable.card_street_coffee_walk, R.drawable.silhouette_street_coffee_walk),
        poseEntry("street_brick_foot_up", "Brick Wall Foot-Up", "Street", "✨ Lean shoulders on wall, plant one sole back with hands in pockets", DefaultStandingLandmarks, R.drawable.card_street_brick_foot_up, R.drawable.silhouette_street_brick_foot_up),
        poseEntry("street_sunglasses_adjust", "Sunglasses Adjust", "Street", "✨ Pinch glasses temple lightly, angle torso 45° & shift weight back", DefaultStandingLandmarks, R.drawable.card_street_sunglasses_adjust, R.drawable.silhouette_street_sunglasses_adjust),
        poseEntry("street_railing_gaze", "Railing City Gaze", "Street", "✨ Rest forearm on railing, keep soft 3/4 profile & cross ankles", DefaultStandingLandmarks, R.drawable.card_street_railing_gaze, R.drawable.silhouette_street_railing_gaze),
        poseEntry("street_plaza_pocket", "Plaza Pocket Stand", "Street", "✨ Hook thumbs in pockets with elbow gap, soften front knee", DefaultStandingLandmarks, R.drawable.card_street_plaza_pocket, R.drawable.silhouette_street_plaza_pocket),
        poseEntry("street_alley_walk_away", "Alley Walk-Away Profile", "Street", "✨ Turn head into clean 90° profile while walking naturally forward", DefaultStandingLandmarks, R.drawable.card_street_alley_walk_away, R.drawable.silhouette_street_alley_walk_away)
    )

    private val cafePoses = listOf(
        poseEntry("cafe_coffee_break", "Coffee Break Chin Rest", "Café", "✨ Rest chin softly on hand, sit with one knee up", DefaultSittingLandmarks, R.drawable.card_cafe_coffee_break, R.drawable.silhouette_cafe_coffee_break),
        poseEntry("cafe_casual_sip", "The Casual Sip", "Café", "✨ Hold cup with both hands, look softly out the window", DefaultSittingLandmarks, R.drawable.card_cafe_casual_sip, R.drawable.silhouette_cafe_casual_sip),
        poseEntry("cafe_chair_lean", "Sideways Chair Lean", "Café", "✨ Drape one arm over chair back, place one foot forward", DefaultSittingLandmarks, R.drawable.card_cafe_chair_lean, R.drawable.silhouette_cafe_chair_lean),
        poseEntry("cafe_window_stool", "Window Stool Sit", "Café", "✨ Gaze softly toward window, rest forearms on counter & hook one foot", DefaultSittingLandmarks, R.drawable.card_cafe_window_stool, R.drawable.silhouette_cafe_window_stool),
        poseEntry("cafe_morning_read", "Morning Read Candid", "Café", "✨ Look down naturally at page, hold book lightly & cross ankles", DefaultSittingLandmarks, R.drawable.card_cafe_morning_read, R.drawable.silhouette_cafe_morning_read),
        poseEntry("cafe_terrace_lean", "Terrace Bistro Lean", "Café", "✨ Angle shoulders 45° sideways, rest one elbow on table & relax knees", DefaultSittingLandmarks, R.drawable.card_cafe_terrace_lean, R.drawable.silhouette_cafe_terrace_lean),
        poseEntry("cafe_espresso_bar", "Espresso Bar Stand", "Café", "✨ Lean hip lightly on counter, hold espresso cup & cross front ankle", DefaultStandingLandmarks, R.drawable.card_cafe_espresso_bar, R.drawable.silhouette_cafe_espresso_bar),
        poseEntry("cafe_table_stir", "Table Stir Candid", "Café", "✨ Lean shoulders forward, look aside mid-conversation & stir cup", DefaultSittingLandmarks, R.drawable.card_cafe_table_stir, R.drawable.silhouette_cafe_table_stir),
        poseEntry("cafe_doorway_exit", "Café Doorway Exit", "Café", "✨ Turn 3/4 toward lens, hold takeaway cup at waist & hand in pocket", DefaultStandingLandmarks, R.drawable.card_cafe_doorway_exit, R.drawable.silhouette_cafe_doorway_exit),
        poseEntry("cafe_corner_booth", "Corner Booth Focus", "Café", "✨ Touch temple lightly with fingers & face soft window side-light", DefaultSittingLandmarks, R.drawable.card_cafe_corner_booth, R.drawable.silhouette_cafe_corner_booth)
    )

    private val carPoses = listOf(
        poseEntry("car_hood_lean", "Hood / Side-Panel Lean", "Car", "✨ Lean back casually against car, stretch one foot forward", DefaultStandingLandmarks, R.drawable.card_car_hood_lean, R.drawable.silhouette_car_hood_lean),
        poseEntry("car_driver_door", "Open Driver's Door Sit", "Car", "✨ Keep one foot on pavement, rest arm on wheel/door frame", DefaultSittingLandmarks, R.drawable.card_car_driver_door, R.drawable.silhouette_car_driver_door),
        poseEntry("car_passenger_window", "Passenger Window Frame", "Car", "✨ Rest elbow on window frame, chin softly on hand", DefaultSittingLandmarks, R.drawable.card_car_passenger_window, R.drawable.silhouette_car_passenger_window),
        poseEntry("car_side_mirror_lean", "Side-Mirror Lean", "Car", "✨ Rest one hand on mirror, tuck other in pocket & cross ankles", DefaultStandingLandmarks, R.drawable.card_car_side_mirror_lean, R.drawable.silhouette_car_side_mirror_lean),
        poseEntry("car_open_trunk_sit", "Open Trunk Sit", "Car", "✨ Brace one palm behind hip, rest forearm on thigh & relax feet", DefaultSittingLandmarks, R.drawable.card_car_open_trunk_sit, R.drawable.silhouette_car_open_trunk_sit),
        poseEntry("car_driver_wheel_pov", "Driver Wheel POV", "Car", "✨ Rest one hand atop wheel, prop elbow on sill & turn chin softly", DefaultSittingLandmarks, R.drawable.card_car_driver_wheel_pov, R.drawable.silhouette_car_driver_wheel_pov),
        poseEntry("car_roofline_door_stand", "Roofline Door Stand", "Car", "✨ Rest forearm along roofline, angle torso 45° & soften front knee", DefaultStandingLandmarks, R.drawable.card_car_roofline_door_stand, R.drawable.silhouette_car_roofline_door_stand),
        poseEntry("car_backseat_window_gaze", "Backseat Window Gaze", "Car", "✨ Prop elbow on window ledge, rest jaw on knuckles in golden light", DefaultSittingLandmarks, R.drawable.card_car_backseat_window_gaze, R.drawable.silhouette_car_backseat_window_gaze),
        poseEntry("car_walk_by_touch", "Car Walk-By Touch", "Car", "✨ Brush fingertips along fender, hold glasses & keep natural stride", DefaultStandingLandmarks, R.drawable.card_car_walk_by_touch, R.drawable.silhouette_car_walk_by_touch),
        poseEntry("car_front_bumper_crouch", "Front Bumper Crouch", "Car", "✨ Stagger one knee lower, clasp hands over knee beside headlight", DefaultSittingLandmarks, R.drawable.card_car_front_bumper_crouch, R.drawable.silhouette_car_front_bumper_crouch)
    )

    private val stairsPoses = listOf(
        poseEntry("stairs_step_up", "The Step-Up", "Stairs", "✨ Step 1-2 stairs up, rest hand on handrail, body angled", DefaultStandingLandmarks, R.drawable.card_stairs_step_up, R.drawable.silhouette_stairs_step_up),
        poseEntry("stairs_low_sit", "Low-Angle Stair Sit", "Stairs", "✨ Lean back on hands, extend one leg toward the camera", DefaultSittingLandmarks, R.drawable.card_stairs_low_sit, R.drawable.silhouette_stairs_low_sit),
        poseEntry("stairs_railing_profile", "Railing Lean Profile", "Stairs", "✨ Rest forearm on handrail, keep soft 3/4 jawline & cross ankles", DefaultStandingLandmarks, R.drawable.card_stairs_railing_profile, R.drawable.silhouette_stairs_railing_profile),
        poseEntry("stairs_forward_elbow_sit", "Forward Elbow Sit", "Stairs", "✨ Brace elbows on thighs, clasp hands & plant feet one step lower", DefaultSittingLandmarks, R.drawable.card_stairs_forward_elbow_sit, R.drawable.silhouette_stairs_forward_elbow_sit),
        poseEntry("stairs_ascend_lookback", "Ascend Look-Back", "Stairs", "✨ Step one foot higher, keep free hand in pocket & turn chin back", DefaultStandingLandmarks, R.drawable.card_stairs_ascend_lookback, R.drawable.silhouette_stairs_ascend_lookback),
        poseEntry("stairs_spiral_gaze", "Spiral Stair Gaze", "Stairs", "✨ Follow curve with light grip, lift chin toward overhead light", DefaultStandingLandmarks, R.drawable.card_stairs_spiral_gaze, R.drawable.silhouette_stairs_spiral_gaze),
        poseEntry("stairs_stoop_coffee", "Stoop Coffee Pause", "Stairs", "✨ Rest iced cup on raised knee, stagger feet & relax side smile", DefaultSittingLandmarks, R.drawable.card_stairs_stoop_coffee, R.drawable.silhouette_stairs_stoop_coffee),
        poseEntry("stairs_jacket_walk", "Jacket Shoulder Walk", "Stairs", "✨ Drape blazer over one shoulder, relax free arm & step smoothly", DefaultStandingLandmarks, R.drawable.card_stairs_jacket_walk, R.drawable.silhouette_stairs_jacket_walk),
        poseEntry("stairs_high_angle_lookup", "High-Angle Look-Up", "Stairs", "✨ Lean shoulder softly on wall, stagger feet & tilt chin to high lens", DefaultStandingLandmarks, R.drawable.card_stairs_high_angle_lookup, R.drawable.silhouette_stairs_high_angle_lookup),
        poseEntry("stairs_diagonal_lounge", "Diagonal Step Lounge", "Stairs", "✨ Brace back palm on upper step, angle torso 45° & extend front leg", DefaultSittingLandmarks, R.drawable.card_stairs_diagonal_lounge, R.drawable.silhouette_stairs_diagonal_lounge)
    )

    private val beachPoses = listOf(
        poseEntry("beach_horizon_sit", "Horizon Sit Gaze", "Beach", "✨ Sit with one knee up, look thoughtfully toward horizon", DefaultSittingLandmarks, R.drawable.card_beach_horizon_sit, R.drawable.silhouette_beach_horizon_sit),
        poseEntry("beach_walk", "Beach Walk", "Beach", "✨ Walk barefoot along shoreline, keep chin slightly up", DefaultStandingLandmarks, R.drawable.card_beach_walk, R.drawable.silhouette_beach_walk)
    )

    private val naturePoses = listOf(
        poseEntry("nature_rock_sit", "Rock Sit Pose", "Nature", "✨ Rest arms on knees, look calmly into the distance", DefaultSittingLandmarks, R.drawable.card_nature_rock_sit, R.drawable.silhouette_nature_rock_sit),
        poseEntry("nature_summit_stand", "Summit Stand", "Nature", "✨ Place one foot on higher rock, hold backpack straps", DefaultStandingLandmarks, R.drawable.card_nature_summit_stand, R.drawable.silhouette_nature_summit_stand)
    )

    private val neonPoses = listOf(
        poseEntry("neon_wall_lean", "Neon Wall Lean", "Neon", "✨ Lean against brick wall, bend one knee back", DefaultStandingLandmarks, R.drawable.card_neon_wall_lean, R.drawable.silhouette_neon_wall_lean)
    )

    private val mirrorPoses = listOf(
        poseEntry("mirror_ootd_45", "45° Mirror OOTD", "Mirror", "✨ Stand at 45° angle to mirror, one hand in pocket", DefaultStandingLandmarks, R.drawable.card_mirror_ootd_45, R.drawable.silhouette_mirror_ootd_45)
    )

    private val indoorPoses = listOf(
        poseEntry("indoor_couch_lounge", "Couch Lounge", "Indoor", "✨ Drape arm on sofa backrest, cross ankles naturally", DefaultSittingLandmarks, R.drawable.card_indoor_couch_lounge, R.drawable.silhouette_indoor_couch_lounge),
        poseEntry("indoor_doorway_lean", "Doorway Threshold Lean", "Indoor", "✨ Lean one shoulder on doorframe, cross legs at ankle", DefaultStandingLandmarks, R.drawable.card_indoor_doorway_lean, R.drawable.silhouette_indoor_doorway_lean)
    )

    private val gymPoses = listOf(
        poseEntry("gym_mid_set", "Mid-Set Concentration", "Gym", "✨ Brace elbow on thigh, look down with intense focus", DefaultSittingLandmarks, R.drawable.card_gym_mid_set, R.drawable.silhouette_gym_mid_set),
        poseEntry("gym_cable_pull", "Sideways Cable Pull", "Gym", "✨ Stand shoulder-width apart, keep core tight", DefaultStandingLandmarks, R.drawable.card_gym_cable_pull, R.drawable.silhouette_gym_cable_pull),
        poseEntry("gym_bench_rest", "Bench Rest & Gaze", "Gym", "✨ Sit on bench, clasp hands forward, look to the side", DefaultSittingLandmarks, R.drawable.card_gym_bench_rest, R.drawable.silhouette_gym_bench_rest),
        poseEntry("gym_pullup_back", "Pull-Up Bar Back", "Gym", "✨ Grip bar wide, cross ankles behind for back definition", DefaultStandingLandmarks, R.drawable.card_gym_pullup_back, R.drawable.silhouette_gym_pullup_back)
    )

    private val museumPoses = listOf(
        poseEntry("museum_painting_gaze", "Gallery Gaze", "Museum", "✨ Angle body 45° to art, keep one hand in pocket", DefaultStandingLandmarks, R.drawable.card_museum_painting_gaze, R.drawable.silhouette_museum_painting_gaze),
        poseEntry("museum_bench_sit", "Gallery Bench Sit", "Museum", "✨ Sit on front edge, angle knees to side & gaze off-camera", DefaultSittingLandmarks, R.drawable.card_museum_bench_sit, R.drawable.silhouette_museum_bench_sit),
        poseEntry("museum_sculpture_profile", "Sculpture Profile", "Museum", "✨ Turn 90° side profile, keep chin slightly down", DefaultStandingLandmarks, R.drawable.card_museum_sculpture_profile, R.drawable.silhouette_museum_sculpture_profile),
        poseEntry("museum_stair_pause", "Staircase Pause", "Museum", "✨ Pause mid-step, rest hand on railing & glance back", DefaultStandingLandmarks, R.drawable.card_museum_stair_pause, R.drawable.silhouette_museum_stair_pause),
        poseEntry("museum_wall_stride", "Gallery Walk-By", "Museum", "✨ Walk slowly past wall, relax arms & look slightly away", DefaultStandingLandmarks, R.drawable.card_museum_wall_stride, R.drawable.silhouette_museum_wall_stride),
        poseEntry("museum_atrium_lookup", "Atrium Skylight", "Museum", "✨ Face overhead light, lift chin slightly & relax shoulders", DefaultStandingLandmarks, R.drawable.card_museum_atrium_lookup, R.drawable.silhouette_museum_atrium_lookup),
        poseEntry("museum_column_lean", "Column Lean", "Museum", "✨ Rest shoulder lightly, cross front ankle & frame gallery", DefaultStandingLandmarks, R.drawable.card_museum_column_lean, R.drawable.silhouette_museum_column_lean),
        poseEntry("museum_brochure_candid", "Exhibit Candid", "Museum", "✨ Hold map at chest, relax fingers & look down naturally", DefaultStandingLandmarks, R.drawable.card_museum_brochure_candid, R.drawable.silhouette_museum_brochure_candid),
        poseEntry("museum_window_light", "Window Side-Light", "Museum", "✨ Turn 45° to window, rest hand on ledge & look out softly", DefaultStandingLandmarks, R.drawable.card_museum_window_light, R.drawable.silhouette_museum_window_light),
        poseEntry("museum_glass_reflection", "Gallery Reflection", "Museum", "✨ Angle camera to glass, step close for reflection", DefaultStandingLandmarks, R.drawable.card_museum_glass_reflection, R.drawable.silhouette_museum_glass_reflection)
    )

    val entries: List<PoseCatalogEntry> =
        streetPoses +
        cafePoses +
        carPoses +
        stairsPoses +
        beachPoses +
        naturePoses +
        neonPoses +
        mirrorPoses +
        indoorPoses +
        gymPoses +
        museumPoses
}
