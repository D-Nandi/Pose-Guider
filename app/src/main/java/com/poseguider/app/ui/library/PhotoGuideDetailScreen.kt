package com.poseguider.app.ui.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.ui.theme.GoldSparkleIcon
import com.poseguider.app.ui.theme.LuminaCreamLight
import com.poseguider.app.ui.theme.LuminaFabShadow
import com.poseguider.app.ui.theme.LuminaGlassBorder
import com.poseguider.app.ui.theme.LuminaGlassCard
import com.poseguider.app.ui.theme.LuminaGlassShadow
import com.poseguider.app.ui.theme.LuminaIconSquircle
import com.poseguider.app.ui.theme.LuminaNavy
import com.poseguider.app.ui.theme.LuminaNavyMuted
import com.poseguider.app.ui.theme.LuminaNavySubtle
import com.poseguider.app.ui.theme.LuminaSurfaceLow
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.LuminaTypography
import com.poseguider.app.ui.theme.LuminaWaveBackground

@Composable
fun PhotoGuideDetailScreen(
    tipId: String,
    onNavigateBack: () -> Unit,
    onTryPosesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tip = remember(tipId) {
        PHOTO_GUIDE_TIPS.firstOrNull { it.id == tipId } ?: PHOTO_GUIDE_TIPS.first()
    }
    val scrollState = rememberScrollState()

    LuminaWaveBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Back Button + Category Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(LuminaTomato.copy(alpha = 0.14f))
                        .border(1.dp, LuminaTomato.copy(alpha = 0.35f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tip.category.uppercase(),
                        color = LuminaTomato,
                        style = LuminaTypography.labelSmall,
                        fontSize = 11.sp
                    )
                }
            }

            // Full Visual Guide Image Card
            LuminaGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(LuminaCreamLight)
                ) {
                    Image(
                        painter = painterResource(id = tip.imageRes),
                        contentDescription = tip.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Simple & Easy-to-Read Rule Explanation Card
            LuminaGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LuminaIconSquircle(size = 46.dp, cornerRadius = 15.dp) {
                            Text(text = tip.emoji, fontSize = 22.sp)
                        }
                        Text(
                            text = tip.title,
                            color = LuminaNavy,
                            style = LuminaTypography.headlineMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = tip.simpleExplanation,
                        color = LuminaNavyMuted,
                        style = LuminaTypography.bodyLarge,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )

                    // Numbered Easy Steps
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(LuminaSurfaceLow.copy(alpha = 0.78f))
                            .border(1.dp, LuminaGlassBorder, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "HOW TO DO IT",
                            color = LuminaNavy,
                            style = LuminaTypography.labelMedium
                        )

                        tip.steps.forEachIndexed { index, step ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(LuminaTomato),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        color = Color.White,
                                        style = LuminaTypography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = step,
                                    color = LuminaNavyMuted,
                                    style = LuminaTypography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Pro Tip Highlight
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LuminaTomato.copy(alpha = 0.08f))
                            .border(1.dp, LuminaTomato.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldSparkleIcon(size = 14.dp)
                        Text(
                            text = "PRO TIP:",
                            color = LuminaTomato,
                            style = LuminaTypography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = tip.proTip,
                            color = LuminaNavySubtle,
                            style = LuminaTypography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action CTA
            Button(
                onClick = onTryPosesClick,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(10.dp, RoundedCornerShape(28.dp), spotColor = LuminaFabShadow),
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
                        text = "Try a Pose in Viewfinder",
                        style = LuminaTypography.labelLarge,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
