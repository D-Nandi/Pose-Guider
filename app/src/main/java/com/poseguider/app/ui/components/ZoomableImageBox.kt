package com.poseguider.app.ui.components

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.ui.theme.CameraSurfaceGlass
import com.poseguider.app.ui.theme.LuminaTomato
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Interactive image viewer supporting two-finger pinch-to-zoom (1x..5x),
 * single-finger panning while zoomed, double-tap zoom toggle, and optional
 * press-and-hold callback (e.g., to peek the original unedited photo).
 *
 * When zoom is at 1x, single-finger horizontal swipes pass through unconsumed
 * so parent HorizontalPagers keep working smoothly.
 */
@Composable
fun ZoomableImageBox(
    bitmap: Bitmap,
    contentDescription: String,
    modifier: Modifier = Modifier,
    resetKey: Any? = null,
    contentScale: ContentScale = ContentScale.Fit,
    enableHoldGesture: Boolean = false,
    onHoldStart: () -> Unit = {},
    onHoldEnd: () -> Unit = {},
    showZoomBadge: Boolean = true,
    badgeAlignment: Alignment = Alignment.TopEnd
) {
    val coroutineScope = rememberCoroutineScope()
    val latestHoldEnabled by rememberUpdatedState(enableHoldGesture)
    val latestOnHoldStart by rememberUpdatedState(onHoldStart)
    val latestOnHoldEnd by rememberUpdatedState(onHoldEnd)

    var scale by remember(resetKey) { mutableFloatStateOf(1f) }
    var offset by remember(resetKey) { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var lastTapTimeMs by remember { mutableLongStateOf(0L) }

    fun clampOffset(candidate: Offset, targetScale: Float): Offset {
        if (targetScale <= 1.01f || boxSize.width <= 0 || boxSize.height <= 0) {
            return Offset.Zero
        }
        val maxX = (boxSize.width * (targetScale - 1f)) * 0.5f
        val maxY = (boxSize.height * (targetScale - 1f)) * 0.5f
        return Offset(
            x = candidate.x.coerceIn(-maxX, maxX),
            y = candidate.y.coerceIn(-maxY, maxY)
        )
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { boxSize = it }
            .pointerInput(resetKey) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = SystemClock.uptimeMillis()
                    var totalPan = Offset.Zero
                    var movedBeyondSlop = false
                    var wasMultiTouch = false
                    var holdTriggered = false

                    val holdJob = if (latestHoldEnabled) {
                        coroutineScope.launch {
                            delay(220L)
                            if (!movedBeyondSlop && !wasMultiTouch) {
                                holdTriggered = true
                                latestOnHoldStart()
                            }
                        }
                    } else {
                        null
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount == 0) break

                            if (pressedCount >= 2) {
                                wasMultiTouch = true
                                holdJob?.cancel()
                                if (holdTriggered) {
                                    holdTriggered = false
                                    latestOnHoldEnd()
                                }
                            }

                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            totalPan += panChange

                            if (totalPan.getDistance() > touchSlop || abs(zoomChange - 1f) > 0.01f) {
                                movedBeyondSlop = true
                                holdJob?.cancel()
                                if (holdTriggered) {
                                    holdTriggered = false
                                    latestOnHoldEnd()
                                }
                            }

                            val shouldTransform = wasMultiTouch ||
                                abs(zoomChange - 1f) > 0.01f ||
                                scale > 1.02f

                            if (shouldTransform) {
                                val nextScale = (scale * zoomChange).coerceIn(1f, 5f)
                                val nextOffset = if (nextScale <= 1.01f) {
                                    Offset.Zero
                                } else {
                                    clampOffset(offset + panChange, nextScale)
                                }
                                scale = nextScale
                                offset = nextOffset
                                event.changes.forEach { change ->
                                    if (change.positionChanged()) change.consume()
                                }
                            }
                        }
                    } finally {
                        holdJob?.cancel()
                        if (holdTriggered) {
                            latestOnHoldEnd()
                        }
                    }

                    val elapsed = SystemClock.uptimeMillis() - downTime
                    if (!wasMultiTouch && !movedBeyondSlop && elapsed < 250L) {
                        val now = SystemClock.uptimeMillis()
                        if (now - lastTapTimeMs < 280L) {
                            lastTapTimeMs = 0L
                            if (scale > 1.05f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                val targetScale = 2.5f
                                val centerX = boxSize.width * 0.5f
                                val centerY = boxSize.height * 0.5f
                                val tapFocusOffset = Offset(
                                    x = (centerX - down.position.x) * (targetScale - 1f),
                                    y = (centerY - down.position.y) * (targetScale - 1f)
                                )
                                scale = targetScale
                                offset = clampOffset(tapFocusOffset, targetScale)
                            }
                        } else {
                            lastTapTimeMs = now
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        )

        if (showZoomBadge && scale > 1.04f) {
            Row(
                modifier = Modifier
                    .align(badgeAlignment)
                    .padding(12.dp)
                    .background(CameraSurfaceGlass, CircleShape)
                    .clickable {
                        scale = 1f
                        offset = Offset.Zero
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f×", scale),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Reset",
                    color = LuminaTomato,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
