package com.poseguider.app.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Reusable Lumina Glass canvas background with organic deep-navy corner waves
 * and luminous gold/white contour arcs, matching the Stitch code.html reference.
 * Uses drawWithCache so paths and brushes are allocated only when canvas size changes.
 */
@Composable
fun LuminaWaveBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaCreamCanvas)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height

                    // Top-left wave scaled from reference 280x240 viewBox
                    val topScale = (w * 0.72f) / 280f
                    val topOffsetX = -40.dp.toPx()
                    val topOffsetY = -40.dp.toPx()

                    fun tx(x: Float) = topOffsetX + x * topScale
                    fun ty(y: Float) = topOffsetY + y * topScale

                    val topWavePath = Path().apply {
                        moveTo(tx(-20f), ty(-20f))
                        lineTo(tx(220f), ty(-20f))
                        cubicTo(tx(180f), ty(50f), tx(140f), ty(90f), tx(70f), ty(140f))
                        cubicTo(tx(20f), ty(180f), tx(-10f), ty(190f), tx(-20f), ty(200f))
                        close()
                    }
                    val topGoldArc = Path().apply {
                        moveTo(tx(-10f), ty(10f))
                        cubicTo(tx(60f), ty(50f), tx(130f), ty(90f), tx(195f), ty(40f))
                    }
                    val topWhiteArc = Path().apply {
                        moveTo(tx(-20f), ty(60f))
                        cubicTo(tx(50f), ty(110f), tx(110f), ty(150f), tx(170f), ty(115f))
                    }
                    val topBrush = Brush.linearGradient(
                        colors = listOf(LuminaNavyDark, LuminaNavy, LuminaNavyMedium),
                        start = Offset(tx(-20f), ty(-20f)),
                        end = Offset(tx(190f), ty(180f))
                    )

                    // Bottom-right wave scaled from reference 340x300 viewBox
                    val botScale = (w * 0.85f) / 340f
                    val botOffsetX = w - (340f * botScale) + 32.dp.toPx()
                    val botOffsetY = h - (300f * botScale) + 32.dp.toPx()

                    fun bx(x: Float) = botOffsetX + x * botScale
                    fun by(y: Float) = botOffsetY + y * botScale

                    val bottomWavePath = Path().apply {
                        moveTo(bx(110f), by(320f))
                        cubicTo(bx(140f), by(240f), bx(200f), by(200f), bx(280f), by(170f))
                        cubicTo(bx(310f), by(158f), bx(335f), by(152f), bx(360f), by(150f))
                        lineTo(bx(360f), by(320f))
                        close()
                    }
                    val bottomGoldArc = Path().apply {
                        moveTo(bx(80f), by(320f))
                        cubicTo(bx(125f), by(220f), bx(200f), by(175f), bx(350f), by(140f))
                    }
                    val bottomWhiteArc = Path().apply {
                        moveTo(bx(160f), by(320f))
                        cubicTo(bx(200f), by(250f), bx(250f), by(220f), bx(360f), by(190f))
                    }
                    val bottomBrush = Brush.linearGradient(
                        colors = listOf(LuminaNavyDark, LuminaNavy, LuminaNavyWaveLight),
                        start = Offset(bx(120f), by(320f)),
                        end = Offset(bx(330f), by(170f))
                    )

                    val goldStroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    val whiteStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)

                    onDrawBehind {
                        drawPath(path = topWavePath, brush = topBrush)
                        drawPath(path = topGoldArc, color = LuminaWaveGoldArc, style = goldStroke)
                        drawPath(path = topWhiteArc, color = LuminaWaveWhiteArc, style = whiteStroke)

                        drawPath(path = bottomWavePath, brush = bottomBrush)
                        drawPath(path = bottomGoldArc, color = LuminaWaveGoldArc, style = goldStroke)
                        drawPath(path = bottomWhiteArc, color = LuminaWaveWhiteArc, style = whiteStroke)
                    }
                }
        )

        content()
    }
}

/**
 * Signature frosted-glass card container for Lumina Glass UI.
 * Uses translucent gradient fill, 28dp rounded corners, specular top-edge sheen,
 * reflective white border, and navy-tinted ambient shadow.
 *
 * When [enableInteractive3D] is true, adds touch-position-aware 3D perspective tilt,
 * subtle scale compression (~0.985f), dynamic elevation, floating glass depth circles,
 * and responsive reflective highlights using spring physics without blocking clicks.
 */
@Composable
fun LuminaGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    enableInteractive3D: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    if (!enableInteractive3D) {
        val cardModifier = modifier
            .luminaGlassCard(cornerRadius = cornerRadius)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

        Box(
            modifier = cardModifier,
            content = content
        )
        return
    }

    val density = LocalDensity.current.density
    val coroutineScope = rememberCoroutineScope()
    var isPressed by remember { mutableStateOf(false) }
    var isClickFeedbackActive by remember { mutableStateOf(false) }
    var isNavigating by remember { mutableStateOf(false) }
    var targetNormX by remember { mutableFloatStateOf(0f) }
    var targetNormY by remember { mutableFloatStateOf(0f) }

    val isEffectActive = isPressed || isClickFeedbackActive

    // Single continuous spring preserves velocity across press, drag, and release.
    // Animatable values are read ONLY inside graphicsLayer and drawWithContent
    // so there are ZERO recompositions and ZERO shadow relayouts during animation.
    val pressProgress = remember { Animatable(0f) }
    val normXAnim = remember { Animatable(0f) }
    val normYAnim = remember { Animatable(0f) }

    val silkySpring = remember {
        spring<Float>(
            dampingRatio = 0.86f,
            stiffness = 650f
        )
    }

    LaunchedEffect(isEffectActive, targetNormX, targetNormY) {
        launch {
            pressProgress.animateTo(
                targetValue = if (isEffectActive) 1f else 0f,
                animationSpec = silkySpring
            )
        }
        launch {
            normXAnim.animateTo(
                targetValue = if (isEffectActive) targetNormX else 0f,
                animationSpec = silkySpring
            )
        }
        launch {
            normYAnim.animateTo(
                targetValue = if (isEffectActive) targetNormY else 0f,
                animationSpec = silkySpring
            )
        }
    }

    val maxTiltDegX = 6.5f
    val maxTiltDegY = 5.5f

    val interactiveModifier = modifier
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val firstChange = event.changes.firstOrNull()
                    if (firstChange == null) {
                        isPressed = false
                        continue
                    }

                    when (event.type) {
                        PointerEventType.Press, PointerEventType.Move -> {
                            val anyPressed = event.changes.any { it.pressed }
                            if (anyPressed && size.width > 0 && size.height > 0) {
                                val halfW = size.width / 2f
                                val halfH = size.height / 2f
                                targetNormX = ((firstChange.position.x - halfW) / halfW).coerceIn(-1f, 1f)
                                targetNormY = ((firstChange.position.y - halfH) / halfH).coerceIn(-1f, 1f)
                                isPressed = true
                            } else {
                                isPressed = false
                            }
                        }

                        PointerEventType.Release, PointerEventType.Exit -> {
                            isPressed = false
                        }
                    }
                }
            }
        }
        .graphicsLayer {
            val p = pressProgress.value
            val nx = normXAnim.value
            val ny = normYAnim.value
            cameraDistance = 12f * density
            rotationX = -ny * maxTiltDegX * p
            rotationY = nx * maxTiltDegY * p
            val s = 1f - (0.020f * p) // 1.0f -> 0.980f
            scaleX = s
            scaleY = s
        }
        .luminaGlassCard(cornerRadius = cornerRadius)
        .drawWithCache {
            val w = size.width
            val h = size.height
            val orb1Base = Offset(w * 0.84f, h * 0.22f)
            val orb2Base = Offset(w * 0.16f, h * 0.82f)
            val orb1Radius = h * 0.44f
            val orb2Radius = h * 0.34f
            val rimStrokePx = 1.dp.toPx()

            onDrawWithContent {
                val p = pressProgress.value
                val nx = normXAnim.value
                val ny = normYAnim.value

                val shiftPxX = nx * (w * 0.055f)
                val shiftPxY = ny * (h * 0.09f)

                val orb1Center = Offset(orb1Base.x + shiftPxX, orb1Base.y + shiftPxY)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f + 0.16f * p),
                            Color.Transparent
                        ),
                        center = orb1Center,
                        radius = orb1Radius
                    ),
                    radius = orb1Radius,
                    center = orb1Center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f + 0.18f * p),
                    radius = orb1Radius * 0.72f,
                    center = orb1Center,
                    style = Stroke(width = rimStrokePx)
                )

                val orb2Center = Offset(orb2Base.x - shiftPxX * 0.65f, orb2Base.y - shiftPxY * 0.65f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LuminaNavy.copy(alpha = 0.035f + 0.03f * p),
                            Color.Transparent
                        ),
                        center = orb2Center,
                        radius = orb2Radius
                    ),
                    radius = orb2Radius,
                    center = orb2Center
                )

                drawContent()

                if (p > 0.01f) {
                    val glowCenter = Offset(
                        x = (w * 0.5f) + (nx * w * 0.36f),
                        y = (h * 0.5f) + (ny * h * 0.36f)
                    )
                    val glowRadius = w * 0.56f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.32f * p),
                                Color.Transparent
                            ),
                            center = glowCenter,
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = glowCenter
                    )
                }
            }
        }
        .then(
            if (onClick != null) {
                Modifier.clickable {
                    if (!isNavigating) {
                        isNavigating = true
                        isClickFeedbackActive = true
                        coroutineScope.launch {
                            delay(85L)
                            isClickFeedbackActive = false
                            onClick()
                            isNavigating = false
                        }
                    }
                }
            } else {
                Modifier
            }
        )

    Box(
        modifier = interactiveModifier,
        content = content
    )
}

/**
 * Inner squircle container for category & feature icons (56dp, 20dp radius).
 */
@Composable
fun LuminaIconSquircle(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .luminaIconSquircle(cornerRadius = cornerRadius),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Spherical liquid-glass Floating Action Button in vibrant tomato red.
 */
@Composable
fun LuminaGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                spotColor = LuminaFabShadow,
                ambientColor = LuminaFabShadow
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LuminaTomatoLight, LuminaTomato, LuminaTomatoDark)
                )
            )
            .drawWithCache {
                val glossBrush = Brush.radialGradient(
                    colors = listOf(Color(0x66FFFFFF), Color.Transparent),
                    center = Offset(this.size.width * 0.35f, this.size.height * 0.25f),
                    radius = this.size.width * 0.5f
                )
                onDrawWithContent {
                    drawCircle(brush = glossBrush)
                    drawContent()
                }
            }
            .border(width = 1.5.dp, color = Color(0x59FFFFFF), shape = CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Glossy tomato-red PRO pill badge with subtle top inner highlight.
 */
@Composable
fun LuminaProBadge(
    text: String = "PRO",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(elevation = 4.dp, shape = CircleShape, spotColor = LuminaFabShadow)
            .clip(CircleShape)
            .background(LuminaProBadgeBrush)
            .border(width = 0.75.dp, color = Color(0x80FFFFFF), shape = CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            style = LuminaTypography.labelSmall,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Crisp 4-point gold sparkle star vector matching Stitch SVG motifs.
 */
@Composable
fun GoldSparkleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LuminaGold
) {
    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val cx = w / 2f
                val cy = h / 2f
                val innerX = w * 0.1125f
                val innerY = h * 0.1125f

                val starPath = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(cx + innerX, cy - innerY)
                    lineTo(w, cy)
                    lineTo(cx + innerX, cy + innerY)
                    lineTo(cx, h)
                    lineTo(cx - innerX, cy + innerY)
                    lineTo(0f, cy)
                    lineTo(cx - innerX, cy - innerY)
                    close()
                }
                onDrawBehind {
                    drawPath(path = starPath, color = tint)
                }
            }
    )
}

/**
 * Reusable screen transition container for single-activity state-driven navigation.
 * Applies a restrained horizontal slide + fade (340ms, FastOutSlowInEasing)
 * in the forward or backward direction based on [isForward].
 */
@Composable
fun <T> LuminaScreenTransition(
    targetState: T,
    isForward: (initial: T, target: T) -> Boolean,
    modifier: Modifier = Modifier,
    contentKey: (T) -> Any = { it as Any },
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        contentKey = contentKey,
        transitionSpec = {
            val forward = isForward(initialState, targetState)
            val silkyEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            val duration = 180
            val slideIn = slideInHorizontally(
                animationSpec = tween(durationMillis = duration, easing = silkyEase),
                initialOffsetX = { fullWidth -> if (forward) fullWidth / 9 else -fullWidth / 9 }
            ) + fadeIn(
                animationSpec = tween(durationMillis = duration, easing = silkyEase)
            )
            val slideOut = slideOutHorizontally(
                animationSpec = tween(durationMillis = duration, easing = silkyEase),
                targetOffsetX = { fullWidth -> if (forward) -fullWidth / 14 else fullWidth / 14 }
            ) + fadeOut(
                animationSpec = tween(durationMillis = 140, easing = silkyEase)
            )
            ContentTransform(targetContentEnter = slideIn, initialContentExit = slideOut)
        },
        label = "LuminaScreenTransition"
    ) { state ->
        content(state)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun LuminaDesignSystemPreview() {
    LuminaWaveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldSparkleIcon(size = 20.dp)
                Text(
                    text = "Frame Your Moment",
                    style = LuminaTypography.displayLarge,
                    color = LuminaNavy
                )
                GoldSparkleIcon(size = 20.dp)
            }

            Text(
                text = "pick your vibe & step in",
                style = LuminaTypography.bodyLarge,
                color = LuminaNavyMuted
            )

            LuminaGlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {}
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LuminaIconSquircle {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = LuminaNavy,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Solo Studio",
                                style = LuminaTypography.headlineSmall,
                                color = LuminaNavy
                            )
                            Text(
                                text = "standout portraits, effortlessly",
                                style = LuminaTypography.bodySmall,
                                color = LuminaNavySubtle
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = LuminaTomato
                    )
                }
            }

            LuminaGlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {}
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Photo Guides & Tips",
                            style = LuminaTypography.titleMedium,
                            color = LuminaNavy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        LuminaProBadge()
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = LuminaTomato
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(modifier = Modifier.fillMaxWidth()) {
                LuminaGlassFab(
                    onClick = {},
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Import Photo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
