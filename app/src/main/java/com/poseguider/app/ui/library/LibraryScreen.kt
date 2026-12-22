package com.poseguider.app.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.R
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.ui.library.components.CategoryCard
import com.poseguider.app.ui.theme.GoldSparkleIcon
import com.poseguider.app.ui.theme.LuminaGlassCard
import com.poseguider.app.ui.theme.LuminaGlassFab
import com.poseguider.app.ui.theme.LuminaIconSquircle
import com.poseguider.app.ui.theme.LuminaNavy
import com.poseguider.app.ui.theme.LuminaNavyMuted
import com.poseguider.app.ui.theme.LuminaNavySubtle
import com.poseguider.app.ui.theme.LuminaProBadge
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.LuminaTypography
import com.poseguider.app.ui.theme.LuminaWaveBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onCategorySelected: (String) -> Unit,
    onPoseSelected: (PoseGuide) -> Unit,
    onImportPhotoClick: () -> Unit,
    onPhotoGuidesClick: () -> Unit = {},
    onFilterStudioClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    @Suppress("UNUSED_VARIABLE")
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val heroTitle = stringResource(R.string.home_hero_title).replace("✨", "").trim()
    val sectionTitle = stringResource(R.string.home_section_features).replace("✨", "").trim()
    val featureTitle = stringResource(R.string.feature_photo_guides_title).replace("✨", "").trim()
    val studioTitle = stringResource(R.string.feature_filter_studio_title).trim()

    LuminaWaveBackground(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Brand Title with 4-point Gold Sparkles
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldSparkleIcon(size = 20.dp)
                Text(
                    text = heroTitle,
                    color = LuminaNavy,
                    style = LuminaTypography.displayLarge
                )
                GoldSparkleIcon(size = 20.dp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.home_hero_subtitle),
                color = LuminaNavyMuted,
                style = LuminaTypography.bodyLarge
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Primary Pose Category Cards
            CategoryCard(
                title = stringResource(R.string.category_solo_title),
                subtitle = stringResource(R.string.category_solo_subtitle),
                iconContent = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = LuminaNavy,
                        modifier = Modifier.size(26.dp)
                    )
                },
                onClick = { onCategorySelected("solo") }
            )

            Spacer(modifier = Modifier.height(14.dp))

            CategoryCard(
                title = stringResource(R.string.category_couples_title),
                subtitle = stringResource(R.string.category_couples_subtitle),
                iconContent = {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = LuminaTomato,
                        modifier = Modifier.size(26.dp)
                    )
                },
                onClick = { onCategorySelected("couples") }
            )

            Spacer(modifier = Modifier.height(14.dp))

            CategoryCard(
                title = stringResource(R.string.category_group_title),
                subtitle = stringResource(R.string.category_group_subtitle),
                iconContent = {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = LuminaNavy,
                        modifier = Modifier.size(26.dp)
                    )
                },
                onClick = { onCategorySelected("group") }
            )

            Spacer(modifier = Modifier.height(34.dp))

            // Mid-Section Banner / Divider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldSparkleIcon(size = 15.dp)
                Text(
                    text = sectionTitle,
                    color = LuminaNavy,
                    style = LuminaTypography.titleMedium,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                GoldSparkleIcon(size = 15.dp)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.home_section_features_sub),
                color = LuminaNavySubtle,
                style = LuminaTypography.bodySmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Photo Guides & Tips Card with PRO badge
            FeatureGlassCard(
                title = featureTitle,
                subtitle = stringResource(R.string.feature_photo_guides_sub),
                badgeText = stringResource(R.string.badge_new),
                icon = Icons.Default.PhotoCamera,
                onClick = onPhotoGuidesClick
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Studio & Manual Enhancer Card
            FeatureGlassCard(
                title = studioTitle,
                subtitle = stringResource(R.string.feature_filter_studio_sub),
                badgeText = stringResource(R.string.badge_studio),
                icon = Icons.Default.AutoFixHigh,
                onClick = onFilterStudioClick
            )

            Spacer(modifier = Modifier.height(92.dp)) // Clearance for FAB
        }

        // Spherical Liquid-Glass Tomato-Red FAB to Import Reference Photo
        LuminaGlassFab(
            onClick = onImportPhotoClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 22.dp, bottom = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = "Import Reference Photo",
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureGlassCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    LuminaGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp,
        enableInteractive3D = true,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(56.dp)) {
                    LuminaIconSquircle(
                        size = 56.dp,
                        cornerRadius = 20.dp
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = LuminaNavy,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    GoldSparkleIcon(
                        size = 14.dp,
                        tint = LuminaTomato,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title,
                            color = LuminaNavy,
                            style = LuminaTypography.titleMedium,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        GoldSparkleIcon(
                            size = 13.dp,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        LuminaProBadge(
                            text = badgeText,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Text(
                        text = subtitle,
                        color = LuminaNavySubtle,
                        style = LuminaTypography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = LuminaTomato,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
