package com.poseguider.app.ui.camera.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.poseguider.app.data.poses.PoseCatalog
import com.poseguider.app.domain.model.AlignmentResult
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.ui.camera.OverlayMode
import com.poseguider.app.ui.theme.CameraGridLine
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.NeonGreenLock

/**
 * Renders the aesthetic artistic line-art contour silhouette overlay (matching Image 4 reference).
 * Projects the exact human outline corresponding to the selected pose illustration.
 * Switches seamlessly to vibrant Electric Neon Green (#00E676) upon body alignment lock.
 */
@Composable
fun SilhouetteOverlay(
    guide: PoseGuide?,
    alignmentResult: AlignmentResult,
    overlayMode: OverlayMode = OverlayMode.OUTLINE,
    outlineColor: Color = LuminaTomato,
    opacity: Float = 0.50f,
    isFrontCamera: Boolean = false,
    isGridVisible: Boolean = false,
    outlineOffsetX: () -> Float = { 0f },
    outlineOffsetY: () -> Float = { 0f },
    outlineScale: () -> Float = { 1f },
    modifier: Modifier = Modifier
) {
    val activeColor = if (alignmentResult.isAligned) NeonGreenLock else outlineColor

    val silhouetteRes = PoseCatalog.silhouetteDrawableFor(guide?.id)

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Draw Rule-of-Thirds Grid & Corner Framing Brackets
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            if (isGridVisible) {
                val oneThirdW = canvasWidth / 3.0f
                val twoThirdW = canvasWidth * 2.0f / 3.0f
                val oneThirdH = canvasHeight / 3.0f
                val twoThirdH = canvasHeight * 2.0f / 3.0f

                drawLine(CameraGridLine, Offset(oneThirdW, 0f), Offset(oneThirdW, canvasHeight), strokeWidth = 1f)
                drawLine(CameraGridLine, Offset(twoThirdW, 0f), Offset(twoThirdW, canvasHeight), strokeWidth = 1f)
                drawLine(CameraGridLine, Offset(0f, oneThirdH), Offset(canvasWidth, oneThirdH), strokeWidth = 1f)
                drawLine(CameraGridLine, Offset(0f, twoThirdH), Offset(canvasWidth, twoThirdH), strokeWidth = 1f)
            }

            val bracketColor = activeColor.copy(alpha = 0.85f)
            val bracketLen = 42.0f
            val strokeWidth = 3.5f

            // Top-Left
            drawLine(bracketColor, Offset(24f, 24f), Offset(24f + bracketLen, 24f), strokeWidth = strokeWidth)
            drawLine(bracketColor, Offset(24f, 24f), Offset(24f, 24f + bracketLen), strokeWidth = strokeWidth)
            // Bottom-Left
            drawLine(bracketColor, Offset(24f, canvasHeight - 24f), Offset(24f + bracketLen, canvasHeight - 24f), strokeWidth = strokeWidth)
            drawLine(bracketColor, Offset(24f, canvasHeight - 24f), Offset(24f, canvasHeight - 24f - bracketLen), strokeWidth = strokeWidth)
            // Top-Right
            drawLine(bracketColor, Offset(canvasWidth - 24f, 24f), Offset(canvasWidth - 24f - bracketLen, 24f), strokeWidth = strokeWidth)
            drawLine(bracketColor, Offset(canvasWidth - 24f, 24f), Offset(canvasWidth - 24f, 24f + bracketLen), strokeWidth = strokeWidth)
            // Bottom-Right
            drawLine(bracketColor, Offset(canvasWidth - 24f, canvasHeight - 24f), Offset(canvasWidth - 24f - bracketLen, canvasHeight - 24f), strokeWidth = strokeWidth)
            drawLine(bracketColor, Offset(canvasWidth - 24f, canvasHeight - 24f), Offset(canvasWidth - 24f, canvasHeight - 24f - bracketLen), strokeWidth = strokeWidth)
        }

        // 2. High-Accuracy Silhouette Contour Overlay + Optional Transparent Portrait Inside (Both / Photo modes)
        val showOutline = overlayMode == OverlayMode.OUTLINE || overlayMode == OverlayMode.BOTH
        val showPortrait = overlayMode == OverlayMode.PHOTO || overlayMode == OverlayMode.BOTH

        if (guide != null && (showOutline || showPortrait)) {
            val context = LocalContext.current
            val flipX = if (isFrontCamera) -1f else 1f
            val customOutlineBitmap = remember(guide.vectorSvgPath) {
                if (guide.isCustom && guide.vectorSvgPath.isNotBlank()) {
                    BitmapFactory.decodeFile(guide.vectorSvgPath)?.asImageBitmap()
                } else {
                    null
                }
            }
            val portraitCutoutBitmap = remember(guide.referenceImagePath) {
                val refPath = guide.referenceImagePath
                if (!refPath.isNullOrBlank()) {
                    try {
                        if (refPath.startsWith("content://") || refPath.startsWith("file://")) {
                            context.contentResolver.openInputStream(Uri.parse(refPath))?.use { stream ->
                                BitmapFactory.decodeStream(stream)?.asImageBitmap()
                            }
                        } else {
                            BitmapFactory.decodeFile(refPath)?.asImageBitmap()
                        }
                    } catch (_: Exception) {
                        null
                    }
                } else {
                    null
                }
            }
            val activePainter = if (customOutlineBitmap != null) {
                BitmapPainter(customOutlineBitmap)
            } else {
                painterResource(id = silhouetteRes)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 72.dp)
                    .graphicsLayer {
                        val s = outlineScale()
                        translationX = outlineOffsetX()
                        translationY = outlineOffsetY()
                        scaleX = flipX * s
                        scaleY = s
                    },
                contentAlignment = Alignment.Center
            ) {
                // Portrait Layer inside the outline (50% default opacity with transparent cutout background)
                if (showPortrait && portraitCutoutBitmap != null) {
                    val portraitAlpha = if (overlayMode == OverlayMode.BOTH) {
                        opacity.coerceIn(0.20f, 0.75f)
                    } else {
                        opacity
                    }
                    Image(
                        bitmap = portraitCutoutBitmap,
                        contentDescription = "${guide.title} reference portrait",
                        contentScale = ContentScale.Fit,
                        alpha = portraitAlpha,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (showOutline) {
                    // Pass 1: Outer Neon Bloom / Aura Glow (preserves transparent regions)
                    Image(
                        painter = activePainter,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(activeColor.copy(alpha = opacity * 0.75f)),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(8.dp)
                    )

                    // Pass 2: Crisp Inner Contour Outline
                    Image(
                        painter = activePainter,
                        contentDescription = "${guide.title} outline",
                        colorFilter = ColorFilter.tint(activeColor.copy(alpha = opacity)),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
