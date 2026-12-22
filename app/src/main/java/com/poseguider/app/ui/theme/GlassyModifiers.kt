package com.poseguider.app.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Frosted-glass card modifier for legacy light blush surfaces:
 * translucent gradient fill + specular highlight rim + soft ambient shadow.
 */
fun Modifier.glassyLightCard(cornerRadius: Dp = 24.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(elevation = 6.dp, shape = shape, spotColor = Color(0x24FF2D7A))
        .clip(shape)
        .background(GlassyLightSurfaceBrush)
        .border(width = 1.25.dp, brush = GlassyLightBorderBrush, shape = shape)
}

/**
 * Frosted-glass container modifier for dark camera & review overlays:
 * smoked translucent obsidian fill + crisp specular glass rim.
 */
fun Modifier.glassyDarkPanel(cornerRadius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(GlassyDarkSurfaceBrush)
        .border(width = 1.dp, brush = GlassyDarkBorderBrush, shape = shape)
}

/**
 * Lumina Glass frosted card modifier matching the Stitch GlassyUI reference:
 * translucent cream-white gradient, 1.5dp reflective white border,
 * specular top-edge sheen, inner bevel highlight, and navy-tinted ambient shadow.
 */
fun Modifier.luminaGlassCard(
    cornerRadius: Dp = 28.dp,
    elevation: Dp = 10.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            spotColor = LuminaGlassShadow,
            ambientColor = LuminaGlassShadow
        )
        .clip(shape)
        .background(LuminaGlassSurfaceBrush)
        .drawWithCache {
            val radiusPx = cornerRadius.toPx()
            val sheenWidth = size.width * 0.8f
            val sheenStartX = size.width * 0.1f
            val sheenStrokePx = 1.5.dp.toPx()
            val innerBevelBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x59FFFFFF),
                    Color.Transparent,
                    Color(0x26FFFFFF)
                )
            )
            onDrawWithContent {
                drawContent()
                // Inner bevel wash
                drawRoundRect(
                    brush = innerBevelBrush,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Glossy specular top-edge sheen (matches .glass-card::before)
                drawLine(
                    brush = LuminaTopSheenBrush,
                    start = Offset(sheenStartX, sheenStrokePx * 0.5f),
                    end = Offset(sheenStartX + sheenWidth, sheenStrokePx * 0.5f),
                    strokeWidth = sheenStrokePx
                )
            }
        }
        .border(width = 1.5.dp, color = LuminaGlassBorder, shape = shape)
}

/**
 * Lumina Glass squircle modifier for inner icon containers (56dp, 20dp radius).
 */
fun Modifier.luminaIconSquircle(cornerRadius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = 4.dp,
            shape = shape,
            spotColor = LuminaGlassShadow,
            ambientColor = LuminaGlassShadow
        )
        .clip(shape)
        .background(LuminaSquircleBrush)
        .border(width = 1.dp, color = Color(0xE6FFFFFF), shape = shape)
}

/**
 * Applies native hardware-accelerated RenderEffect blur on Android 12+ (API 31+)
 * for background/backdrop layers, with a safe zero-cost no-op fallback on API 26-30.
 * Never apply this to live camera previews or foreground text containers.
 */
fun Modifier.luminaBackdropBlur(radiusDp: Dp = 20.dp): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.graphicsLayer {
            val radiusPx = radiusDp.toPx()
            if (radiusPx > 0f) {
                renderEffect = RenderEffect
                    .createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        }
    } else {
        this
    }
}
