package com.poseguider.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light Blush Theme Colors
val PrimaryPink = Color(0xFFFF2D7A)
val PrimaryPinkHover = Color(0xFFE02068)
val BlushBackground = Color(0xFFFFF3F6)
val BlushSurface = Color(0xFFFFFFFF)
val BlushCardBorder = Color(0xFFFFE1EA)
val TextDarkBurgundy = Color(0xFF2D121B)
val TextMutedPlum = Color(0xFF8C707B)

// Camera Dark & Neon Colors
val ObsidianCameraBg = Color(0xFF0E0B12)
val CameraSurfaceGlass = Color(0xB81A141F)
val CameraSurfacePanel = Color(0xFF16131B)
val NeonOutlinePink = Color(0xFFFF337F)
val NeonGreenLock = Color(0xFF00E676)
val CameraGridLine = Color(0x38FFFFFF)
val CameraControlInactive = Color(0xFFD0C7D5)

// Gradients & Glassy UI Brushes
val CyanPinkBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF4DEEEA), Color(0xFFE60067))
)
val ShutterGlowBrush = Brush.radialGradient(
    colors = listOf(Color(0x80FF2D7A), Color(0x00FF2D7A))
)
val GlassyLightSurfaceBrush = Brush.linearGradient(
    colors = listOf(Color(0xD9FFFFFF), Color(0x99FFF0F6))
)
val GlassyLightBorderBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFFFFFFF), Color(0x66FF2D7A))
)
val GlassyDarkSurfaceBrush = Brush.linearGradient(
    colors = listOf(Color(0xB8211A29), Color(0x8A120E18))
)
val GlassyDarkBorderBrush = Brush.linearGradient(
    colors = listOf(Color(0x52FFFFFF), Color(0x18FF2D7A))
)
val GlassyBlushCanvasBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFE9F2), Color(0xFFFFF5F9), Color(0xFFF6E9FF))
)

// ============================================================================
// Lumina Glass / GlassyUI Design System Tokens (Stitch Reference)
// ============================================================================

val LuminaCreamCanvas = Color(0xFFF8F5EF)
val LuminaCreamLight = Color(0xFFFDF9F1)
val LuminaSurfaceLow = Color(0xFFF7F3EB)
val LuminaSurfaceContainer = Color(0xFFF1EDE6)
val LuminaSurfaceHigh = Color(0xFFECE8E0)
val LuminaSurfaceDim = Color(0xFFDDDAD2)

val LuminaNavy = Color(0xFF14213D)
val LuminaNavyDark = Color(0xFF0B132B)
val LuminaNavyMedium = Color(0xFF1F2D4A)
val LuminaNavyWaveLight = Color(0xFF243454)
val LuminaNavyMuted = Color(0xB314213D) // 70% opacity
val LuminaNavySubtle = Color(0xA614213D) // 65% opacity
val LuminaOutline = Color(0xFF75777E)
val LuminaOutlineVariant = Color(0xFFC5C6CE)

val LuminaTomato = Color(0xFFE74732)
val LuminaTomatoLight = Color(0xFFFF7360)
val LuminaTomatoDark = Color(0xFFB82B19)
val LuminaTomatoDeep = Color(0xFF8A1406)
val LuminaProRedStart = Color(0xFFF0523E)
val LuminaProRedEnd = Color(0xFFDB3823)

val LuminaGold = Color(0xFFF6B834)
val LuminaAmber = Color(0xFFE2952A)
val LuminaWaveGoldArc = Color(0x73FFEBB4) // rgba(255, 235, 180, 0.45)
val LuminaWaveWhiteArc = Color(0x33FFFFFF) // rgba(255, 255, 255, 0.20)

val LuminaGlassBorder = Color(0xD9FFFFFF) // rgba(255, 255, 255, 0.85)
val LuminaGlassHighlight = Color(0xF2FFFFFF) // rgba(255, 255, 255, 0.95)
val LuminaGlassShadow = Color(0x1414213D) // rgba(20, 33, 61, 0.08)
val LuminaFabShadow = Color(0x7AE74732) // Warm tomato-red ambient shadow

val LuminaGlassSurfaceBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xB8FFFFFF), // rgba(255, 255, 255, 0.72)
        Color(0x59FFFFFF), // rgba(255, 255, 255, 0.35)
        Color(0x73FDF9F1)  // rgba(253, 249, 241, 0.45)
    )
)

val LuminaSquircleBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xE6FFFFFF), // rgba(255, 255, 255, 0.90)
        Color(0xA6F8F5EF)  // rgba(248, 245, 239, 0.65)
    )
)

val LuminaProBadgeBrush = Brush.linearGradient(
    colors = listOf(LuminaProRedStart, LuminaProRedEnd)
)

val LuminaTopSheenBrush = Brush.horizontalGradient(
    colors = listOf(Color.Transparent, Color(0xF2FFFFFF), Color.Transparent)
)

val LuminaWaveTopBrush = Brush.linearGradient(
    colors = listOf(LuminaNavyDark, LuminaNavy, LuminaNavyMedium)
)

val LuminaWaveBottomBrush = Brush.linearGradient(
    colors = listOf(LuminaNavyDark, LuminaNavy, LuminaNavyWaveLight)
)
