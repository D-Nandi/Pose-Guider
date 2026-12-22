package com.poseguider.app.ui.library

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.R
import com.poseguider.app.data.poses.PoseCatalog
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.ui.camera.components.ArtisticPoseContours
import com.poseguider.app.ui.theme.GoldSparkleIcon
import com.poseguider.app.ui.theme.LuminaFabShadow
import com.poseguider.app.ui.theme.LuminaGlassBorder
import com.poseguider.app.ui.theme.LuminaGlassCard
import com.poseguider.app.ui.theme.LuminaGlassShadow
import com.poseguider.app.ui.theme.LuminaNavy
import com.poseguider.app.ui.theme.LuminaNavyMuted
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.LuminaTypography
import com.poseguider.app.ui.theme.LuminaWaveBackground
import com.poseguider.app.ui.theme.luminaGlassCard

/**
 * Pose Selection Screen matching Image 1 ("Masculine Solo Poses / Choose a pose to try").
 * Displays filter tabs, aesthetic illustrated cards with callout tips, and the "Continue With This Pose" action.
 */
@Composable
fun PoseSelectionScreen(
    categoryTitle: String = "Masculine Solo Poses",
    onNavigateBack: () -> Unit,
    onContinueWithPose: (PoseGuide) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSoloSection = !categoryTitle.equals("couples", ignoreCase = true) &&
        !categoryTitle.equals("group", ignoreCase = true)
    var selectedGender by remember(categoryTitle) { mutableStateOf("Men") }
    val poses = remember(categoryTitle, selectedGender) {
        when {
            categoryTitle.equals("couples", ignoreCase = true) -> ArtisticPoseContours.GROUP_BUNDLED_POSES
            categoryTitle.equals("group", ignoreCase = true) -> ArtisticPoseContours.SQUAD_BUNDLED_POSES
            selectedGender == "Women" -> ArtisticPoseContours.WOMEN_BUNDLED_POSES
            else -> ArtisticPoseContours.BUNDLED_POSES
        }
    }
    var selectedPoseId by remember(categoryTitle, selectedGender) { mutableStateOf(poses.first().id) }
    var selectedTab by remember(categoryTitle, selectedGender) { mutableStateOf("All") }
    val tabs = remember(poses) {
        listOf("All") + poses.map { it.category }.distinct()
    }
    val filteredPoses = remember(selectedTab, poses) {
        if (selectedTab == "All") poses else poses.filter { it.category == selectedTab }
    }

    val selectedPose = poses.firstOrNull { it.id == selectedPoseId } ?: poses.first()

    LuminaWaveBackground(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top App Bar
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

                // Men | Women Toggle (Only shown in Solo Studio section)
                if (isSoloSection) {
                    LuminaGlassCard(
                        cornerRadius = 22.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("Men", "Women").forEach { gender ->
                                val isGenderSelected = selectedGender == gender
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isGenderSelected) LuminaNavy else Color.Transparent)
                                        .clickable {
                                            if (selectedGender != gender) {
                                                selectedGender = gender
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = gender,
                                        color = if (isGenderSelected) Color.White else LuminaNavy,
                                        style = LuminaTypography.labelLarge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Title & Subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldSparkleIcon(size = 18.dp)
                Text(
                    text = when {
                        categoryTitle.equals("couples", ignoreCase = true) -> "Couple & BFF"
                        categoryTitle.equals("group", ignoreCase = true) -> "Crew & Squad"
                        selectedGender == "Women" -> "Women's Lookbook"
                        else -> "Men's Lookbook"
                    },
                    color = LuminaNavy,
                    style = LuminaTypography.displayLarge
                )
                GoldSparkleIcon(size = 18.dp)
            }

            Text(
                text = "Tap a pose to project its live contour",
                color = LuminaNavyMuted,
                style = LuminaTypography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )

            // Filter Tabs Row (Scrollable by Situation / Place)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(tabs) { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) LuminaNavy else Color(0xB8FFFFFF))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) LuminaNavy else LuminaGlassBorder,
                                shape = CircleShape
                            )
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 15.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) Color.White else LuminaNavy,
                            style = LuminaTypography.labelLarge,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }
            }

            // 2-Column Grid of Illustrated Pose Cards (matching Image 1)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 90.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredPoses, key = { it.id }) { pose ->
                    val isSelected = pose.id == selectedPoseId

                    val cardRes = PoseCatalog.cardDrawableFor(pose.id)
                    val cardPainter = painterResource(id = cardRes)
                    val cardAspectRatio = if (cardPainter.intrinsicSize.height > 0f) {
                        cardPainter.intrinsicSize.width / cardPainter.intrinsicSize.height
                    } else {
                        1f
                    }

                    val interactionSource = remember { MutableInteractionSource() }
                    val isCardPressed by interactionSource.collectIsPressedAsState()
                    val cardScale by animateFloatAsState(
                        targetValue = if (isCardPressed) 0.975f else 1f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 550f),
                        label = "poseCardScale"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(cardAspectRatio)
                            .graphicsLayer {
                                scaleX = cardScale
                                scaleY = cardScale
                            }
                            .luminaGlassCard(
                                cornerRadius = 24.dp,
                                elevation = if (isSelected) 14.dp else 8.dp
                            )
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) LuminaTomato else LuminaGlassBorder,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { selectedPoseId = pose.id }
                    ) {
                        // 1. High-Resolution Illustrated Pose Graphic (Exact aspect ratio, no stretching)
                        Image(
                            painter = cardPainter,
                            contentDescription = pose.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        // 2. Category Pill Badge (Top-Right)
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(LuminaNavy.copy(alpha = 0.84f))
                                .border(0.75.dp, Color(0x66FFFFFF), CircleShape)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                .align(Alignment.TopEnd)
                        ) {
                            Text(
                                text = pose.category,
                                color = Color.White,
                                style = LuminaTypography.labelSmall,
                                fontSize = 10.sp
                            )
                        }

                        // 3. Top-Left Selection Checkmark Badge
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(26.dp)
                                    .shadow(4.dp, CircleShape, spotColor = LuminaFabShadow)
                                    .clip(CircleShape)
                                    .background(LuminaTomato)
                                    .border(1.25.dp, Color.White, CircleShape)
                                    .align(Alignment.TopStart),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sticky Action Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = { onContinueWithPose(selectedPose) },
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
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
                        text = "Open in Viewfinder",
                        style = LuminaTypography.labelLarge,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
