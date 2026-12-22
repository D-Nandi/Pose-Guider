package com.poseguider.app.ui.review

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.R
import com.poseguider.app.domain.model.AlignmentResult
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.ui.camera.components.SilhouetteOverlay
import com.poseguider.app.ui.components.ZoomableImageBox
import com.poseguider.app.ui.theme.CameraSurfaceGlass
import com.poseguider.app.ui.theme.ObsidianCameraBg
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.glassyDarkPanel
import kotlinx.coroutines.launch

@Composable
fun QuickCompareSheet(
    capturedPhotoUri: String,
    targetPose: PoseGuide? = null,
    onRetakeClick: () -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

    val capturedBitmap = remember(capturedPhotoUri) {
        try {
            val uri = Uri.parse(capturedPhotoUri)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCameraBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Text(
                text = stringResource(R.string.review_title),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Tab Switcher (Your Shot | Original Pose)
            Row(
                modifier = Modifier
                    .glassyDarkPanel(cornerRadius = 22.dp)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Your Shot", "Original Pose").forEachIndexed { index, label ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) LuminaTomato else Color.Transparent)
                            .clickable {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Swipeable Sidebar Comparison Pager (Page 0 = Your Shot, Page 1 = Original Pose)
            HorizontalPager(
                state = pagerState,
                pageSpacing = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) { page ->
                when (page) {
                    0 -> {
                        // Page 0: Clicked / Captured Image (Full width, natural aspect ratio)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .glassyDarkPanel(cornerRadius = 24.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (capturedBitmap != null) {
                                ZoomableImageBox(
                                    bitmap = capturedBitmap,
                                    contentDescription = "Your Shot",
                                    resetKey = capturedPhotoUri,
                                    contentScale = ContentScale.Fit,
                                    badgeAlignment = Alignment.TopEnd,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(18.dp))
                                )
                            } else {
                                Text(
                                    text = "Captured Shot",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }

                            // Top Pill Badge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                                    .background(CameraSurfaceGlass, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Your Shot",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Bottom Swipe Hint Pill
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xCC16131B))
                                    .clickable {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(1)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.slide_to_see_original_pose),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = LuminaTomato,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        // Page 1: Original Pose Guide
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .glassyDarkPanel(cornerRadius = 24.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (targetPose != null) {
                                SilhouetteOverlay(
                                    guide = targetPose,
                                    alignmentResult = AlignmentResult(score = 100, isAligned = true),
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = "No Pose Guide Selected",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }

                            // Top Pill Badge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                                    .glassyDarkPanel(cornerRadius = 14.dp)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = targetPose?.title ?: "Original Pose",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Bottom Back Hint Pill
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xCC16131B))
                                    .clickable {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(0)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = LuminaTomato,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.slide_back_to_shot),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Page Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                repeat(2) { index ->
                    val isCurrent = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (isCurrent) 22.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) LuminaTomato else Color(0x55FFFFFF))
                    )
                }
            }

            // Action Buttons: Retake vs Keep Shot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedButton(
                    onClick = onRetakeClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LuminaTomato),
                    border = BorderStroke(1.5.dp, LuminaTomato),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        stringResource(R.string.btn_retake),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Button(
                    onClick = onDoneClick,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LuminaTomato)
                ) {
                    Text(
                        stringResource(R.string.btn_save_done),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
