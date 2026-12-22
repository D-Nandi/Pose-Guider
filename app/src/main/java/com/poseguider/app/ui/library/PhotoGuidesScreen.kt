package com.poseguider.app.ui.library

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.R
import com.poseguider.app.ui.theme.GoldSparkleIcon
import com.poseguider.app.ui.theme.LuminaCreamLight
import com.poseguider.app.ui.theme.LuminaFabShadow
import com.poseguider.app.ui.theme.LuminaGlassBorder
import com.poseguider.app.ui.theme.LuminaGlassCard
import com.poseguider.app.ui.theme.LuminaGlassShadow
import com.poseguider.app.ui.theme.LuminaNavy
import com.poseguider.app.ui.theme.LuminaNavyMuted
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.LuminaTypography
import com.poseguider.app.ui.theme.LuminaWaveBackground

data class PhotoGuideTip(
    val id: String,
    val category: String,
    val emoji: String,
    val shortHeadline: String,
    val title: String,
    @DrawableRes val imageRes: Int,
    val simpleExplanation: String,
    val steps: List<String>,
    val proTip: String
)

internal val PHOTO_GUIDE_TIPS = listOf(
    // Photography Tips (9)
    PhotoGuideTip(
        id = "photo_rule_of_thirds",
        category = "Photography",
        emoji = "📐",
        shortHeadline = "Rule of Thirds",
        title = "Rule of Thirds & Eye Line",
        imageRes = R.drawable.guide_rule_of_thirds,
        simpleExplanation = "Instead of putting the person dead-center every time, turn on the 3×3 grid and place their eyes on the top horizontal line. It instantly makes photos look like they were shot by a pro.",
        steps = listOf(
            "Turn on the Grid in the camera Tools panel.",
            "Line up the person's eyes on the upper grid line.",
            "Leave a little extra empty space in the direction they are looking."
        ),
        proTip = "Leave slightly more breathing room in the direction the subject is looking."
    ),
    PhotoGuideTip(
        id = "photo_camera_angle",
        category = "Photography",
        emoji = "📷",
        shortHeadline = "Lower Camera Angle",
        title = "Lower the Camera for Full-Body Shots",
        imageRes = R.drawable.guide_camera_angle,
        simpleExplanation = "Holding the phone at eye level can make legs look shorter. Lower the phone down to waist or chest height so the person looks taller, balanced, and confident.",
        steps = listOf(
            "Bend your knees slightly and hold the phone near waist height.",
            "Keep the phone straight up (avoid tilting it too far backward).",
            "Leave a small space at the top and bottom of the frame."
        ),
        proTip = "Keep the phone vertical (not tilted too far) to avoid distorting proportions."
    ),
    PhotoGuideTip(
        id = "photo_zoom_portrait",
        category = "Photography",
        emoji = "🔍",
        shortHeadline = "2× Portrait Zoom",
        title = "Use 2× Zoom for Flattering Portraits",
        imageRes = R.drawable.guide_zoom_portrait,
        simpleExplanation = "Using 1× up close can slightly stretch noses and faces. Taking two steps back and switching to 2× zoom makes faces look natural and softly blurs the background.",
        steps = listOf(
            "Tap the 2× zoom button at the bottom of the camera.",
            "Take a couple of steps back to frame from the waist or chest up.",
            "Tap the subject's face to keep them sharp."
        ),
        proTip = "Great for waist-up café, street, and close-up portraits."
    ),
    PhotoGuideTip(
        id = "photo_clean_background",
        category = "Photography",
        emoji = "🌿",
        shortHeadline = "Clean Background",
        title = "Scan the Edges & Background",
        imageRes = R.drawable.guide_clean_background,
        simpleExplanation = "Always look behind your friend's head before clicking. A pole, tree branch, or bright sign sticking out of their head ruins a great pose—just take one step left or right to fix it.",
        steps = listOf(
            "Check behind the subject's head for poles, wires, or bright clutter.",
            "Ask the subject or yourself to move one small step left or right.",
            "Aim for a calm, simple background like greenery or a plain wall."
        ),
        proTip = "Leading lines like railings, stairs, or alleyways draw attention right to the subject."
    ),
    PhotoGuideTip(
        id = "photo_leading_lines",
        category = "Photography",
        emoji = "🛤️",
        shortHeadline = "Leading Lines",
        title = "Use Leading Lines to Draw the Eye",
        imageRes = R.drawable.guide_leading_lines,
        simpleExplanation = "Lines in real life—like bridge railings, sidewalks, stairs, or hallways—naturally pull the viewer's eyes straight to the person standing in the middle.",
        steps = listOf(
            "Look for straight lines like paths, railings, or walls.",
            "Place your subject right where those lines meet or point.",
            "Stand centered or slightly to the side so the lines frame them."
        ),
        proTip = "Place your subject right where the lines converge for maximum visual impact."
    ),
    PhotoGuideTip(
        id = "photo_natural_framing",
        category = "Photography",
        emoji = "🪟",
        shortHeadline = "Natural Framing",
        title = "Frame Through Doorways & Arches",
        imageRes = R.drawable.guide_natural_framing,
        simpleExplanation = "Shooting through a doorway, window, or stone arch creates a natural picture frame around the person. It adds depth and makes the photo feel like a movie scene.",
        steps = listOf(
            "Find an archway, doorway, window, or overhanging tree branches.",
            "Have the person stand a few steps beyond the opening.",
            "Stand back and shoot through the opening so it borders the photo."
        ),
        proTip = "Keep the foreground frame slightly out of focus using Portrait mode for a cinematic look."
    ),
    PhotoGuideTip(
        id = "photo_tap_to_focus",
        category = "Photography",
        emoji = "🎯",
        shortHeadline = "Tap to Focus",
        title = "Tap to Focus & Lock Exposure",
        imageRes = R.drawable.guide_tap_to_focus,
        simpleExplanation = "When the sky or background is bright, the camera sometimes makes the person's face dark or blurry. Tapping directly on their face tells the phone to focus and brighten them.",
        steps = listOf(
            "Frame your shot in Photo or Portrait mode.",
            "Tap directly on the person's face on the screen.",
            "Wait for the red focus ring, then press the shutter."
        ),
        proTip = "Especially important in Portrait mode or backlit scenes so the subject stays crisp."
    ),
    PhotoGuideTip(
        id = "photo_headroom_crop",
        category = "Photography",
        emoji = "✂️",
        shortHeadline = "Avoid Joint Crops",
        title = "Avoid Cropping at Joints",
        imageRes = R.drawable.guide_headroom_crop,
        simpleExplanation = "Cutting a photo right at the ankles, knees, or wrists makes the body look awkwardly chopped. Always crop slightly above or below joints, and leave a little space above the head.",
        steps = listOf(
            "Leave a small, comfortable gap above the subject's head.",
            "For half-body shots, crop mid-thigh or just above the waist.",
            "Never slice the frame right through knees, ankles, or hands."
        ),
        proTip = "Crop mid-thigh, mid-calf, or above the waist for the cleanest, magazine-style framing."
    ),
    PhotoGuideTip(
        id = "photo_foreground_depth",
        category = "Photography",
        emoji = "🌸",
        shortHeadline = "Foreground 3D Pop",
        title = "Add Foreground Depth for 3D Pop",
        imageRes = R.drawable.guide_foreground_depth,
        simpleExplanation = "Holding flowers, leaves, or a coffee cup right near the edge of your phone lens creates a soft blur in front. Having a blurred front, sharp person, and soft background makes photos look 3D.",
        steps = listOf(
            "Find leaves, flowers, or a railing close to the camera.",
            "Place it near one edge of the frame so it blurs softly.",
            "Keep your subject sharp in the middle using 2× zoom or Portrait mode."
        ),
        proTip = "Pair foreground elements with 2x zoom or Portrait mode for effortless depth."
    ),

    // Modeling & Posing Tips (4)
    PhotoGuideTip(
        id = "model_triangles",
        category = "Modeling",
        emoji = "🔺",
        shortHeadline = "Create Triangles",
        title = "Create Triangles with Arms & Legs",
        imageRes = R.drawable.guide_triangles,
        simpleExplanation = "Standing with arms straight at your sides looks stiff. Bending an elbow, putting a hand in a pocket, or crossing one leg makes triangle shapes that look natural and stylish.",
        steps = listOf(
            "Bend one arm or tuck a hand lightly into a pocket.",
            "Leave a small gap ('air pocket') between your arm and waist.",
            "Bend or cross one knee slightly instead of locking both legs."
        ),
        proTip = "Leaving a little space ('air pockets') between your arms and torso keeps silhouettes crisp."
    ),
    PhotoGuideTip(
        id = "model_weight_shift",
        category = "Modeling",
        emoji = "🦶",
        shortHeadline = "70% Back Foot",
        title = "Shift 70% Weight to Your Back Foot",
        imageRes = R.drawable.guide_weight_shift,
        simpleExplanation = "Putting equal weight on both feet makes you look flat. Lean most of your weight onto your back foot and turn your shoulders slightly—it instantly creates a relaxed, confident shape.",
        steps = listOf(
            "Put about 70% of your weight on your back foot.",
            "Turn your shoulders slightly (around 45°) away from the camera.",
            "Keep your front knee relaxed and softly bent."
        ),
        proTip = "This creates an effortless S-curve and immediately relaxes your posture."
    ),
    PhotoGuideTip(
        id = "model_jawline",
        category = "Modeling",
        emoji = "✨",
        shortHeadline = "Sharper Jawline",
        title = "Chin Forward & Slightly Down",
        imageRes = R.drawable.guide_jawline,
        simpleExplanation = "Lifting your chin too high shows the underside of your jaw. Instead, push your forehead gently forward toward the camera and lower your chin just a tiny bit for a clean, sharp jawline.",
        steps = listOf(
            "Gently move your forehead slightly forward toward the lens.",
            "Tilt your chin down just a little (about 5–10°).",
            "Relax your neck and shoulders for a natural expression."
        ),
        proTip = "Rest your tongue lightly against the roof of your mouth for an even sharper profile."
    ),
    PhotoGuideTip(
        id = "model_hands_motion",
        category = "Modeling",
        emoji = "🤚",
        shortHeadline = "Soft Hands & Motion",
        title = "Soft Hands & Natural Motion",
        imageRes = R.drawable.guide_hands_motion,
        simpleExplanation = "Tight fists or stiff fingers look awkward in photos. Keep your hands relaxed with softly curved fingers, and try walking slowly or tucking your hair for natural, candid energy.",
        steps = listOf(
            "Shake out your hands and keep fingers softly curved.",
            "Give your hands a simple job—like touching hair, a collar, or a bag.",
            "Walk slowly toward the camera while using the 3s timer."
        ),
        proTip = "Use the 3s timer or burst shots while moving to catch the most genuine expression."
    ),

    // Lighting & Framing Tips (2)
    PhotoGuideTip(
        id = "light_golden_hour",
        category = "Lighting",
        emoji = "🌅",
        shortHeadline = "Golden & Window Light",
        title = "Chase Soft Window or Golden Hour Light",
        imageRes = R.drawable.guide_golden_hour,
        simpleExplanation = "Overhead noon sunlight creates harsh dark shadows under your eyes. Shooting beside a bright window indoors or near sunrise/sunset gives warm, smooth, glowing skin.",
        steps = listOf(
            "Stand near a large window or shoot 1 hour before sunset.",
            "Turn your face about 45° toward the light source.",
            "Avoid standing directly under harsh overhead midday sun."
        ),
        proTip = "Have the subject turn 45° toward the light source for soft dimensional shading."
    ),
    PhotoGuideTip(
        id = "light_backlight",
        category = "Lighting",
        emoji = "💫",
        shortHeadline = "Backlight Halo Glow",
        title = "Use Backlight for a Rim-Light Glow",
        imageRes = R.drawable.guide_backlight,
        simpleExplanation = "Put the sun or bright lights behind the person instead of in front of them. It creates a gorgeous golden outline around their hair and shoulders.",
        steps = listOf(
            "Place the setting sun or street lights behind the subject.",
            "Angle slightly so the light rims their hair and shoulders.",
            "Tap the subject's face on screen to keep their face well-lit."
        ),
        proTip = "Works amazingly with the 'Outline' mode when lining up night or sunset shots."
    )
)

@Composable
fun PhotoGuidesScreen(
    onNavigateBack: () -> Unit,
    onExplorePosesClick: () -> Unit,
    onTipSelected: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val categories = remember { listOf("All", "Photography", "Modeling", "Lighting") }
    var selectedCategory by remember { mutableStateOf("All") }

    val visibleTips = remember(selectedCategory) {
        if (selectedCategory == "All") {
            PHOTO_GUIDE_TIPS
        } else {
            PHOTO_GUIDE_TIPS.filter { it.category == selectedCategory }
        }
    }

    LuminaWaveBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(6.dp, CircleShape, spotColor = LuminaGlassShadow)
                        .clip(CircleShape)
                        .background(Color(0xD9FFFFFF))
                        .border(1.dp, LuminaGlassBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = LuminaNavy
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
            }

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldSparkleIcon(size = 18.dp)
                Text(
                    text = "Photo Guides & Tips",
                    color = LuminaNavy,
                    style = LuminaTypography.displayLarge
                )
                GoldSparkleIcon(size = 18.dp)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Tap any guide card to read the simple step-by-step rule",
                color = LuminaNavyMuted,
                style = LuminaTypography.bodyMedium,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            // Category Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isSelected) LuminaNavy else Color(0xB8FFFFFF)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) LuminaNavy else LuminaGlassBorder,
                                shape = CircleShape
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) Color.White else LuminaNavy,
                            style = LuminaTypography.labelLarge,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }
            }

            // 2-Column Visual Guide Cards Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(visibleTips, key = { it.id }) { tip ->
                    PhotoGuideVisualCard(
                        tip = tip,
                        onClick = { onTipSelected(tip.id) }
                    )
                }
            }
        }

        // Bottom CTA to browse pose guides
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = onExplorePosesClick,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(12.dp, RoundedCornerShape(28.dp), spotColor = LuminaFabShadow),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LuminaTomato,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldSparkleIcon(size = 16.dp, tint = Color.White)
                    Text(
                        text = "Browse Pose Guides",
                        style = LuminaTypography.labelLarge,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoGuideVisualCard(
    tip: PhotoGuideTip,
    onClick: () -> Unit
) {
    LuminaGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // Guide Visual Image (3:4 uncropped)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LuminaCreamLight)
            ) {
                Image(
                    painter = painterResource(id = tip.imageRes),
                    contentDescription = tip.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Very Short Headline + Arrow Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tip.shortHeadline,
                    color = LuminaNavy,
                    style = LuminaTypography.titleMedium,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(LuminaTomato.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open guide details",
                        tint = LuminaTomato,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
