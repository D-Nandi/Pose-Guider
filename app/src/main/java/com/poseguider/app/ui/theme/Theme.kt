package com.poseguider.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val LightColorScheme = lightColorScheme(
    primary = PrimaryPink,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE6EE),
    onPrimaryContainer = Color(0xFF5D0025),
    secondary = TextMutedPlum,
    onSecondary = Color.White,
    background = BlushBackground,
    onBackground = TextDarkBurgundy,
    surface = BlushSurface,
    onSurface = TextDarkBurgundy,
    surfaceVariant = Color(0xFFFFF0F4),
    onSurfaceVariant = TextMutedPlum,
    outline = BlushCardBorder
)

val DarkCameraColorScheme = darkColorScheme(
    primary = PrimaryPink,
    onPrimary = Color.White,
    secondary = NeonGreenLock,
    background = ObsidianCameraBg,
    onBackground = Color.White,
    surface = CameraSurfacePanel,
    onSurface = Color.White,
    surfaceVariant = CameraSurfaceGlass,
    outline = Color(0x33FFFFFF)
)

val LuminaLightColorScheme = lightColorScheme(
    primary = LuminaNavy,
    onPrimary = Color.White,
    primaryContainer = LuminaNavyMedium,
    onPrimaryContainer = Color(0xFF7C89AA),
    secondary = LuminaTomato,
    onSecondary = Color.White,
    secondaryContainer = LuminaTomatoLight,
    onSecondaryContainer = Color(0xFF5B0200),
    tertiary = LuminaAmber,
    onTertiary = Color.White,
    background = LuminaCreamCanvas,
    onBackground = LuminaNavy,
    surface = LuminaCreamLight,
    onSurface = LuminaNavy,
    surfaceVariant = LuminaSurfaceContainer,
    onSurfaceVariant = LuminaNavyMuted,
    outline = LuminaOutlineVariant
)

@Composable
fun PoseGuiderTheme(
    forceDarkCameraTheme: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        forceDarkCameraTheme -> DarkCameraColorScheme
        darkTheme -> DarkCameraColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PoseTypography,
        content = content
    )
}
