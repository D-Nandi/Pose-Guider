package com.poseguider.app.ui.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import com.poseguider.app.ui.camera.rotateBitmapByExif
import android.media.ExifInterface
import java.io.ByteArrayOutputStream
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

enum class FilterCategory(val label: String) {
    ALL("All"),
    CLARITY("HD & Clarity"),
    PORTRAIT("Portrait & Glow"),
    TRENDING("Viral & Gen-Z"),
    FILM("Analog Film"),
    VINTAGE("Vintage & Retro"),
    CINEMATIC("Cinematic"),
    MOODY("Moody & Dark"),
    EFFECTS("Neon & B&W");

    companion object {
        val genreSections: List<FilterCategory>
            get() = entries.filter { it != ALL }
    }
}

/**
 * Manual tonal, color, and optical adjustments applied in Filter Studio.
 * Bipolar sliders range [-1f..+1f] with 0f as neutral; unipolar sliders range [0f..1f].
 */
data class PhotoAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val ambience: Float = 0f,
    val warmth: Float = 0f,
    val tint: Float = 0f,
    val highlights: Float = 0f,
    val shadows: Float = 0f,
    val clarity: Float = 0f,
    val vignette: Float = 0f,
    val fade: Float = 0f,
    val grain: Float = 0f
) {
    fun hasAnyManualEdits(): Boolean {
        return abs(brightness) > 0.005f ||
            abs(contrast) > 0.005f ||
            abs(saturation) > 0.005f ||
            abs(ambience) > 0.005f ||
            abs(warmth) > 0.005f ||
            abs(tint) > 0.005f ||
            abs(highlights) > 0.005f ||
            abs(shadows) > 0.005f ||
            clarity > 0.005f ||
            vignette > 0.005f ||
            fade > 0.005f ||
            grain > 0.005f
    }
}

enum class AdjustmentTool(
    val label: String,
    val min: Float,
    val max: Float
) {
    AMBIENCE("Ambience", -1f, 1f),
    BRIGHTNESS("Brightness", -1f, 1f),
    CONTRAST("Contrast", -1f, 1f),
    SATURATION("Saturation", -1f, 1f),
    CLARITY("Clarity", 0f, 1f),
    WARMTH("Warmth", -1f, 1f),
    TINT("Tint", -1f, 1f),
    HIGHLIGHTS("Highlights", -1f, 1f),
    SHADOWS("Shadows", -1f, 1f),
    VIGNETTE("Vignette", 0f, 1f),
    FADE("Fade", 0f, 1f),
    GRAIN("Grain", 0f, 1f);

    fun getValue(adj: PhotoAdjustments): Float = when (this) {
        AMBIENCE -> adj.ambience
        BRIGHTNESS -> adj.brightness
        CONTRAST -> adj.contrast
        SATURATION -> adj.saturation
        CLARITY -> adj.clarity
        WARMTH -> adj.warmth
        TINT -> adj.tint
        HIGHLIGHTS -> adj.highlights
        SHADOWS -> adj.shadows
        VIGNETTE -> adj.vignette
        FADE -> adj.fade
        GRAIN -> adj.grain
    }

    fun updateValue(adj: PhotoAdjustments, value: Float): PhotoAdjustments {
        val clamped = value.coerceIn(min, max)
        return when (this) {
            AMBIENCE -> adj.copy(ambience = clamped)
            BRIGHTNESS -> adj.copy(brightness = clamped)
            CONTRAST -> adj.copy(contrast = clamped)
            SATURATION -> adj.copy(saturation = clamped)
            CLARITY -> adj.copy(clarity = clamped)
            WARMTH -> adj.copy(warmth = clamped)
            TINT -> adj.copy(tint = clamped)
            HIGHLIGHTS -> adj.copy(highlights = clamped)
            SHADOWS -> adj.copy(shadows = clamped)
            VIGNETTE -> adj.copy(vignette = clamped)
            FADE -> adj.copy(fade = clamped)
            GRAIN -> adj.copy(grain = clamped)
        }
    }
}

/**
 * Curated 8-section x 5-filter preset library (40 presets + Original) inspired by
 * Lightroom CC, Picsart, VSCO, and current social media aesthetics.
 */
enum class StudioFilter(
    val displayName: String,
    val category: FilterCategory,
    val swatchStart: Color,
    val swatchEnd: Color,
    val presetAdjustments: PhotoAdjustments = PhotoAdjustments(),
    val glowAmount: Float = 0f,
    val colorMatrix: FloatArray? = null
) {
    ORIGINAL(
        displayName = "Original",
        category = FilterCategory.ALL,
        swatchStart = Color(0xFFFFFFFF),
        swatchEnd = Color(0xFFD0C7D5)
    ),

    // =========================================================================
    // Section 1: HD & Clarity (5 filters)
    // =========================================================================
    HD_CRISP(
        displayName = "HD Crisp",
        category = FilterCategory.CLARITY,
        swatchStart = Color(0xFF4CC9F0),
        swatchEnd = Color(0xFF4361EE),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.16f,
            saturation = 0.10f,
            ambience = 0.24f,
            highlights = -0.10f,
            shadows = 0.12f,
            clarity = 0.55f
        )
    ),
    DSLR_CLEAN(
        displayName = "DSLR Clean",
        category = FilterCategory.CLARITY,
        swatchStart = Color(0xFF90E0EF),
        swatchEnd = Color(0xFF0077B6),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.06f,
            contrast = 0.12f,
            saturation = 0.08f,
            ambience = 0.20f,
            warmth = 0.06f,
            highlights = -0.14f,
            shadows = 0.18f,
            clarity = 0.40f,
            vignette = 0.20f
        )
    ),
    PRO_DAYLIGHT(
        displayName = "Pro Daylight",
        category = FilterCategory.CLARITY,
        swatchStart = Color(0xFFADE8F4),
        swatchEnd = Color(0xFF48CAE4),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.10f,
            contrast = 0.14f,
            saturation = 0.12f,
            ambience = 0.28f,
            highlights = -0.16f,
            shadows = 0.20f,
            clarity = 0.36f
        )
    ),
    TRUE_VIVID(
        displayName = "True Vivid",
        category = FilterCategory.CLARITY,
        swatchStart = Color(0xFF00F5D4),
        swatchEnd = Color(0xFF00BBF9),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.18f,
            saturation = 0.28f,
            ambience = 0.26f,
            clarity = 0.42f
        )
    ),
    CRYSTAL_SHARP(
        displayName = "Crystal Sharp",
        category = FilterCategory.CLARITY,
        swatchStart = Color(0xFFE0FBFC),
        swatchEnd = Color(0xFF3D5A80),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.20f,
            ambience = 0.22f,
            warmth = -0.08f,
            highlights = -0.08f,
            clarity = 0.68f
        )
    ),

    // =========================================================================
    // Section 2: Portrait & Glow (5 filters)
    // =========================================================================
    CLEAN_GLOW(
        displayName = "Clean Glow",
        category = FilterCategory.PORTRAIT,
        swatchStart = Color(0xFFFFF1E6),
        swatchEnd = Color(0xFFFFD6BA),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.10f,
            contrast = 0.06f,
            saturation = -0.06f,
            ambience = 0.22f,
            warmth = 0.12f,
            shadows = 0.16f,
            clarity = 0.20f
        ),
        glowAmount = 0.18f
    ),
    SOFT_DREAMY(
        displayName = "Soft Glow",
        category = FilterCategory.PORTRAIT,
        swatchStart = Color(0xFFFFE5EC),
        swatchEnd = Color(0xFFFFB3C6),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.08f,
            contrast = -0.04f,
            ambience = 0.16f,
            warmth = 0.14f,
            tint = 0.12f,
            shadows = 0.14f,
            fade = 0.14f
        ),
        glowAmount = 0.42f
    ),
    PEACH_SKIN(
        displayName = "Peach Skin",
        category = FilterCategory.PORTRAIT,
        swatchStart = Color(0xFFFFCAD4),
        swatchEnd = Color(0xFFF4ACB7),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.08f,
            contrast = 0.08f,
            saturation = 0.06f,
            ambience = 0.18f,
            warmth = 0.16f,
            tint = 0.10f,
            shadows = 0.14f,
            clarity = 0.16f
        ),
        glowAmount = 0.22f
    ),
    PORCELAIN(
        displayName = "Porcelain",
        category = FilterCategory.PORTRAIT,
        swatchStart = Color(0xFFF8F9FA),
        swatchEnd = Color(0xFFE2ECE9),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.14f,
            contrast = 0.04f,
            saturation = -0.12f,
            ambience = 0.16f,
            warmth = -0.04f,
            highlights = 0.10f,
            shadows = 0.20f
        ),
        glowAmount = 0.24f
    ),
    STUDIO_SOFT(
        displayName = "Studio Soft",
        category = FilterCategory.PORTRAIT,
        swatchStart = Color(0xFFFDE2E4),
        swatchEnd = Color(0xFFCD9777),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.04f,
            contrast = 0.14f,
            ambience = 0.24f,
            warmth = 0.08f,
            shadows = 0.12f,
            clarity = 0.28f,
            vignette = 0.24f
        )
    ),

    // =========================================================================
    // Section 3: Viral & Gen-Z (5 filters)
    // =========================================================================
    SEOUL_CAFE(
        displayName = "Seoul Café",
        category = FilterCategory.TRENDING,
        swatchStart = Color(0xFFFFE5EC),
        swatchEnd = Color(0xFFFFC2D1),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.12f,
            contrast = 0.06f,
            saturation = -0.08f,
            ambience = 0.18f,
            warmth = 0.10f,
            shadows = 0.18f,
            fade = 0.18f
        ),
        colorMatrix = floatArrayOf(
            1.04f, 0.03f, 0.01f, 0f, 8f,
            0.01f, 1.02f, 0.02f, 0f, 7f,
            0.00f, 0.02f, 0.98f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    GOLDEN_HOUR(
        displayName = "Golden Hour",
        category = FilterCategory.TRENDING,
        swatchStart = Color(0xFFFFB703),
        swatchEnd = Color(0xFFFB8500),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.06f,
            contrast = 0.14f,
            saturation = 0.18f,
            ambience = 0.22f,
            warmth = 0.38f,
            vignette = 0.22f
        ),
        glowAmount = 0.20f
    ),
    Y2K_DIGICAM(
        displayName = "Y2K Digicam",
        category = FilterCategory.TRENDING,
        swatchStart = Color(0xFF72EFDD),
        swatchEnd = Color(0xFFFF2D7A),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.30f,
            saturation = 0.20f,
            clarity = 0.45f,
            shadows = -0.10f,
            vignette = 0.28f,
            grain = 0.26f
        ),
        colorMatrix = floatArrayOf(
            1.06f, -0.02f, 0.00f, 0f, -4f,
            -0.02f, 1.05f, 0.02f, 0f, -2f,
            0.00f, 0.03f, 1.08f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    CLEAN_BEIGE(
        displayName = "Clean Beige",
        category = FilterCategory.TRENDING,
        swatchStart = Color(0xFFEDE0D4),
        swatchEnd = Color(0xFFDDB892),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.08f,
            contrast = 0.06f,
            saturation = -0.18f,
            ambience = 0.16f,
            warmth = 0.18f,
            shadows = 0.16f,
            fade = 0.16f
        )
    ),
    PAPARAZZI(
        displayName = "Paparazzi",
        category = FilterCategory.TRENDING,
        swatchStart = Color(0xFFFFFFFF),
        swatchEnd = Color(0xFF495057),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.04f,
            contrast = 0.38f,
            saturation = 0.06f,
            highlights = 0.16f,
            shadows = -0.18f,
            clarity = 0.56f,
            vignette = 0.36f,
            grain = 0.22f
        )
    ),

    // =========================================================================
    // Section 4: Analog Film (5 filters)
    // =========================================================================
    KODAK_GOLD(
        displayName = "Kodak Gold",
        category = FilterCategory.FILM,
        swatchStart = Color(0xFFFFC857),
        swatchEnd = Color(0xFFE9724C),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.14f,
            saturation = 0.14f,
            warmth = 0.28f,
            shadows = 0.08f,
            fade = 0.16f,
            grain = 0.24f,
            vignette = 0.15f
        ),
        colorMatrix = floatArrayOf(
            1.08f, 0.04f, -0.02f, 0f, 4f,
            0.02f, 1.02f, -0.01f, 0f, 2f,
            -0.03f, 0.00f, 0.88f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    FUJI_CLASSIC(
        displayName = "Fuji Classic",
        category = FilterCategory.FILM,
        swatchStart = Color(0xFF56CFE1),
        swatchEnd = Color(0xFF48BFE3),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.12f,
            saturation = 0.08f,
            warmth = -0.10f,
            tint = -0.10f,
            fade = 0.14f,
            grain = 0.18f
        ),
        colorMatrix = floatArrayOf(
            0.96f, 0.02f, 0.02f, 0f, 2f,
            0.00f, 1.05f, 0.03f, 0f, 3f,
            0.02f, 0.04f, 1.04f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    PORTRA_400(
        displayName = "Portra 400",
        category = FilterCategory.FILM,
        swatchStart = Color(0xFFFED9B7),
        swatchEnd = Color(0xFFF07167),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.08f,
            contrast = 0.08f,
            saturation = -0.06f,
            ambience = 0.18f,
            warmth = 0.14f,
            shadows = 0.16f,
            fade = 0.18f,
            grain = 0.16f
        )
    ),
    CINE_STILL(
        displayName = "CineStill",
        category = FilterCategory.FILM,
        swatchStart = Color(0xFF00AFB9),
        swatchEnd = Color(0xFFE63946),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.22f,
            saturation = 0.12f,
            warmth = -0.14f,
            tint = 0.08f,
            fade = 0.12f,
            vignette = 0.26f,
            grain = 0.22f
        ),
        glowAmount = 0.30f
    ),
    DISPOSABLE(
        displayName = "Disposable",
        category = FilterCategory.FILM,
        swatchStart = Color(0xFFE9C46A),
        swatchEnd = Color(0xFF2A9D8F),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.18f,
            saturation = 0.10f,
            warmth = 0.16f,
            tint = -0.06f,
            fade = 0.28f,
            vignette = 0.24f,
            grain = 0.34f
        )
    ),

    // =========================================================================
    // Section 5: Vintage & Retro (5 filters)
    // =========================================================================
    POLAROID_70(
        displayName = "Polaroid 70",
        category = FilterCategory.VINTAGE,
        swatchStart = Color(0xFFFFD166),
        swatchEnd = Color(0xFFEF476F),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.04f,
            contrast = -0.06f,
            saturation = -0.12f,
            warmth = 0.26f,
            tint = -0.06f,
            fade = 0.34f,
            vignette = 0.30f,
            grain = 0.22f
        )
    ),
    RETRO_WARM(
        displayName = "Retro Warm",
        category = FilterCategory.VINTAGE,
        swatchStart = Color(0xFFF4A261),
        swatchEnd = Color(0xFFE76F51),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.10f,
            saturation = -0.10f,
            warmth = 0.36f,
            shadows = 0.12f,
            fade = 0.24f,
            grain = 0.24f
        )
    ),
    SEPIA_VELVET(
        displayName = "Sepia Velvet",
        category = FilterCategory.VINTAGE,
        swatchStart = Color(0xFFD4A373),
        swatchEnd = Color(0xFF6C584C),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.18f,
            warmth = 0.28f,
            fade = 0.22f,
            vignette = 0.34f,
            grain = 0.18f
        ),
        colorMatrix = floatArrayOf(
            0.39f, 0.77f, 0.19f, 0f, 0f,
            0.35f, 0.69f, 0.17f, 0f, 0f,
            0.27f, 0.53f, 0.13f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    LOFI_FADE(
        displayName = "Lo-Fi Fade",
        category = FilterCategory.VINTAGE,
        swatchStart = Color(0xFFB5838D),
        swatchEnd = Color(0xFF6D6875),
        presetAdjustments = PhotoAdjustments(
            contrast = -0.10f,
            saturation = -0.22f,
            warmth = 0.10f,
            fade = 0.44f,
            vignette = 0.28f,
            grain = 0.28f
        )
    ),
    SUNBAKED(
        displayName = "Sunbaked",
        category = FilterCategory.VINTAGE,
        swatchStart = Color(0xFFFFE66D),
        swatchEnd = Color(0xFFFF6B6B),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.14f,
            contrast = 0.08f,
            saturation = 0.14f,
            warmth = 0.32f,
            highlights = 0.16f,
            fade = 0.20f
        ),
        glowAmount = 0.26f
    ),

    // =========================================================================
    // Section 6: Cinematic (5 filters)
    // =========================================================================
    TEAL_ORANGE(
        displayName = "Teal & Orange",
        category = FilterCategory.CINEMATIC,
        swatchStart = Color(0xFF00B4D8),
        swatchEnd = Color(0xFFFF7B00),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.22f,
            saturation = 0.14f,
            clarity = 0.30f,
            vignette = 0.26f
        ),
        colorMatrix = floatArrayOf(
            1.14f, -0.03f, -0.06f, 0f, 4f,
            -0.01f, 1.02f, 0.02f, 0f, 0f,
            -0.07f, 0.05f, 1.12f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    BLOCKBUSTER(
        displayName = "Blockbuster",
        category = FilterCategory.CINEMATIC,
        swatchStart = Color(0xFF1D3557),
        swatchEnd = Color(0xFFE9C46A),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.28f,
            saturation = 0.06f,
            ambience = 0.24f,
            warmth = 0.08f,
            shadows = -0.14f,
            clarity = 0.36f,
            vignette = 0.34f
        ),
        colorMatrix = floatArrayOf(
            1.08f, 0.00f, -0.04f, 0f, 0f,
            -0.02f, 1.03f, 0.02f, 0f, 0f,
            -0.04f, 0.04f, 1.10f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    DUNE_GOLD(
        displayName = "Dune Gold",
        category = FilterCategory.CINEMATIC,
        swatchStart = Color(0xFFE09F3E),
        swatchEnd = Color(0xFF9E2A2B),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.24f,
            saturation = 0.12f,
            warmth = 0.38f,
            highlights = -0.12f,
            clarity = 0.38f,
            vignette = 0.32f
        )
    ),
    MIDNIGHT_BLUE(
        displayName = "Midnight Blue",
        category = FilterCategory.CINEMATIC,
        swatchStart = Color(0xFF0077B6),
        swatchEnd = Color(0xFF03045E),
        presetAdjustments = PhotoAdjustments(
            brightness = -0.04f,
            contrast = 0.26f,
            saturation = -0.08f,
            warmth = -0.32f,
            clarity = 0.32f,
            vignette = 0.36f
        )
    ),
    INDIE_DRAMA(
        displayName = "Indie Drama",
        category = FilterCategory.CINEMATIC,
        swatchStart = Color(0xFF52796F),
        swatchEnd = Color(0xFF2F3E46),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.20f,
            saturation = -0.20f,
            ambience = 0.18f,
            tint = -0.08f,
            fade = 0.20f,
            vignette = 0.28f
        )
    ),

    // =========================================================================
    // Section 7: Moody & Dark (5 filters)
    // =========================================================================
    MOODY_MATTE(
        displayName = "Moody Matte",
        category = FilterCategory.MOODY,
        swatchStart = Color(0xFF6C757D),
        swatchEnd = Color(0xFF343A40),
        presetAdjustments = PhotoAdjustments(
            brightness = -0.06f,
            contrast = 0.16f,
            saturation = -0.24f,
            clarity = 0.28f,
            fade = 0.42f,
            vignette = 0.38f,
            grain = 0.16f
        )
    ),
    DARK_ACADEMIA(
        displayName = "Dark Academia",
        category = FilterCategory.MOODY,
        swatchStart = Color(0xFF7F5539),
        swatchEnd = Color(0xFF2B1B12),
        presetAdjustments = PhotoAdjustments(
            brightness = -0.10f,
            contrast = 0.24f,
            saturation = -0.18f,
            warmth = 0.20f,
            shadows = -0.16f,
            clarity = 0.30f,
            fade = 0.18f,
            vignette = 0.46f,
            grain = 0.18f
        )
    ),
    RAINY_DAY(
        displayName = "Rainy Day",
        category = FilterCategory.MOODY,
        swatchStart = Color(0xFF8D99AE),
        swatchEnd = Color(0xFF2B2D42),
        presetAdjustments = PhotoAdjustments(
            brightness = -0.04f,
            contrast = 0.14f,
            saturation = -0.28f,
            warmth = -0.24f,
            clarity = 0.34f,
            vignette = 0.30f
        )
    ),
    OBSIDIAN(
        displayName = "Obsidian",
        category = FilterCategory.MOODY,
        swatchStart = Color(0xFF495057),
        swatchEnd = Color(0xFF111111),
        presetAdjustments = PhotoAdjustments(
            brightness = -0.12f,
            contrast = 0.34f,
            saturation = -0.16f,
            shadows = -0.24f,
            clarity = 0.50f,
            vignette = 0.48f
        )
    ),
    FOREST_MIST(
        displayName = "Forest Mist",
        category = FilterCategory.MOODY,
        swatchStart = Color(0xFF40916C),
        swatchEnd = Color(0xFF1B4332),
        presetAdjustments = PhotoAdjustments(
            brightness = -0.04f,
            contrast = 0.16f,
            saturation = -0.14f,
            warmth = -0.10f,
            tint = -0.18f,
            fade = 0.24f,
            vignette = 0.34f
        )
    ),

    // =========================================================================
    // Section 8: Neon & B&W (5 filters)
    // =========================================================================
    NIGHT_NEON(
        displayName = "Night Neon",
        category = FilterCategory.EFFECTS,
        swatchStart = Color(0xFF7B2CBF),
        swatchEnd = Color(0xFF00F5D4),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.24f,
            saturation = 0.28f,
            ambience = 0.22f,
            warmth = -0.16f,
            tint = 0.20f,
            clarity = 0.42f,
            vignette = 0.30f
        )
    ),
    CYBER_POP(
        displayName = "Cyber Pop",
        category = FilterCategory.EFFECTS,
        swatchStart = Color(0xFFFF006E),
        swatchEnd = Color(0xFF3A86FF),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.28f,
            saturation = 0.34f,
            warmth = -0.22f,
            tint = 0.32f,
            clarity = 0.46f,
            vignette = 0.28f
        ),
        glowAmount = 0.28f
    ),
    VAPORWAVE(
        displayName = "Vaporwave",
        category = FilterCategory.EFFECTS,
        swatchStart = Color(0xFFFF70A6),
        swatchEnd = Color(0xFF70D6FF),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.06f,
            contrast = 0.12f,
            saturation = 0.20f,
            warmth = -0.12f,
            tint = 0.40f,
            fade = 0.26f
        ),
        glowAmount = 0.32f
    ),
    BW_NOIR(
        displayName = "B&W Noir",
        category = FilterCategory.EFFECTS,
        swatchStart = Color(0xFFE9ECEF),
        swatchEnd = Color(0xFF212529),
        presetAdjustments = PhotoAdjustments(
            contrast = 0.36f,
            clarity = 0.48f,
            vignette = 0.42f,
            grain = 0.20f
        ),
        colorMatrix = floatArrayOf(
            0.33f, 0.59f, 0.11f, 0f, -6f,
            0.33f, 0.59f, 0.11f, 0f, -6f,
            0.33f, 0.59f, 0.11f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    SILVER_FILM(
        displayName = "Silver Film",
        category = FilterCategory.EFFECTS,
        swatchStart = Color(0xFFF8F9FA),
        swatchEnd = Color(0xFF6C757D),
        presetAdjustments = PhotoAdjustments(
            brightness = 0.06f,
            contrast = 0.16f,
            clarity = 0.26f,
            fade = 0.26f,
            grain = 0.28f,
            vignette = 0.24f
        ),
        colorMatrix = floatArrayOf(
            0.30f, 0.59f, 0.11f, 0f, 4f,
            0.30f, 0.59f, 0.11f, 0f, 4f,
            0.30f, 0.59f, 0.11f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

data class PhotoEditState(
    val filter: StudioFilter = StudioFilter.ORIGINAL,
    val filterIntensity: Float = 1.0f,
    val autoEnhance: Boolean = false,
    val adjustments: PhotoAdjustments = PhotoAdjustments()
) {
    val hasAnyChanges: Boolean
        get() = (filter != StudioFilter.ORIGINAL && filterIntensity > 0.01f) ||
            autoEnhance ||
            adjustments.hasAnyManualEdits()
}

object PhotoEnhancerProcessor {

    /**
     * Decodes a gallery image URI into an EXIF-upright ARGB_8888 Bitmap capped at [maxDim].
     */
    fun loadOrientedBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sampleSize = 1
            var longest = maxOf(srcW, srcH)
            while (longest / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }

            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                try {
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } catch (_: Exception) {
                    ExifInterface.ORIENTATION_NORMAL
                }
            } ?: ExifInterface.ORIENTATION_NORMAL

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val upright = rotateBitmapByExif(decoded, orientation)
            if (upright !== decoded) decoded.recycle()

            val curMax = maxOf(upright.width, upright.height)
            if (curMax > maxDim) {
                val scale = maxDim.toFloat() / curMax.toFloat()
                val targetW = (upright.width * scale).roundToInt().coerceAtLeast(1)
                val targetH = (upright.height * scale).roundToInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(upright, targetW, targetH, true)
                if (scaled !== upright) upright.recycle()
                scaled
            } else if (upright.config != Bitmap.Config.ARGB_8888) {
                val converted = upright.copy(Bitmap.Config.ARGB_8888, false)
                upright.recycle()
                converted
            } else {
                upright
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Applies all preset filter, intensity, Auto Enhance, and manual adjustments to [source]
     * and returns a newly rendered ARGB_8888 Bitmap.
     */
    fun applyEdits(source: Bitmap, state: PhotoEditState): Bitmap {
        if (!state.hasAnyChanges) {
            return source.copy(Bitmap.Config.ARGB_8888, false)
        }
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)
        processPixels(pixels, w, h, state)
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    /**
     * Encodes the edited high-resolution Bitmap to JPEG bytes ready for MediaStore saving.
     */
    fun encodeToJpegBytes(bitmap: Bitmap, quality: Int = 95): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(75, 100), out)
        return out.toByteArray()
    }

    /**
     * Pure-pixel pipeline (JVM-testable) implementing:
     * 1. Scaled preset ColorMatrix blend
     * 2. Warmth & Tint white balance
     * 3. Exposure-style Brightness + Highlights / Shadows / Ambience + S-curve Contrast
     * 4. Saturation & Vibrance + Film Fade
     * 5. Unsharp-mask Clarity & Soft-Glow Halation
     * 6. Radial Vignette & Organic Film Grain
     */
    internal fun processPixels(pixels: IntArray, width: Int, height: Int, state: PhotoEditState) {
        if (width <= 0 || height <= 0 || pixels.size < width * height) return

        val intensity = if (state.filter == StudioFilter.ORIGINAL) 0f else state.filterIntensity.coerceIn(0f, 1f)
        val preset = state.filter.presetAdjustments
        val manual = state.adjustments

        // Combine preset (scaled by intensity) + Auto Enhance + manual adjustments
        val autoBoost = if (state.autoEnhance) 1f else 0f
        val brightness = (preset.brightness * intensity + manual.brightness).coerceIn(-1f, 1f)
        val contrast = (preset.contrast * intensity + manual.contrast + autoBoost * 0.12f).coerceIn(-1f, 1f)
        val saturation = (preset.saturation * intensity + manual.saturation + autoBoost * 0.10f).coerceIn(-1f, 1f)
        val ambience = (preset.ambience * intensity + manual.ambience + autoBoost * 0.22f).coerceIn(-1f, 1f)
        val warmth = (preset.warmth * intensity + manual.warmth).coerceIn(-1f, 1f)
        val tint = (preset.tint * intensity + manual.tint).coerceIn(-1f, 1f)
        val highlights = (preset.highlights * intensity + manual.highlights - autoBoost * 0.08f).coerceIn(-1f, 1f)
        val shadows = (preset.shadows * intensity + manual.shadows + autoBoost * 0.10f).coerceIn(-1f, 1f)
        val clarity = (preset.clarity * intensity + manual.clarity + autoBoost * 0.26f).coerceIn(0f, 1f)
        val vignette = (preset.vignette * intensity + manual.vignette).coerceIn(0f, 1f)
        val fade = (preset.fade * intensity + manual.fade).coerceIn(0f, 1f)
        val grain = (preset.grain * intensity + manual.grain).coerceIn(0f, 1f)
        val glow = (state.filter.glowAmount * intensity).coerceIn(0f, 1f)

        val cm = state.filter.colorMatrix
        val useColorMatrix = cm != null && cm.size >= 15 && intensity > 0.005f

        val gamma = 2.0f.pow(-brightness * 0.65f)
        val contrastSlope = 1f + contrast * 0.72f
        val satScale = 1f + saturation * 0.85f
        val fadeFloor = fade * 0.15f
        val fadeSpan = 1f - fadeFloor * 0.45f

        val total = width * height
        val hasVignette = vignette > 0.005f
        val hasGrain = grain > 0.005f
        val halfW = width * 0.5f
        val halfH = height * 0.5f
        val invHalfW = 1f / halfW.coerceAtLeast(1f)
        val invHalfH = 1f / halfH.coerceAtLeast(1f)

        // Pass 1: Per-pixel tonal & color grading
        for (y in 0 until height) {
            val rowOff = y * width
            val ny = if (hasVignette) (y - halfH) * invHalfH else 0f
            val nySq = ny * ny

            for (x in 0 until width) {
                val idx = rowOff + x
                val px = pixels[idx]
                val a = (px ushr 24) and 0xFF
                var r = ((px ushr 16) and 0xFF) / 255f
                var g = ((px ushr 8) and 0xFF) / 255f
                var b = (px and 0xFF) / 255f

                // 1. Blended ColorMatrix
                if (useColorMatrix && cm != null) {
                    val mr = cm[0] * r + cm[1] * g + cm[2] * b + cm[4] / 255f
                    val mg = cm[5] * r + cm[6] * g + cm[7] * b + cm[9] / 255f
                    val mb = cm[10] * r + cm[11] * g + cm[12] * b + cm[14] / 255f
                    r = r + (mr - r) * intensity
                    g = g + (mg - g) * intensity
                    b = b + (mb - b) * intensity
                }

                // 2. Warmth & Tint
                if (abs(warmth) > 0.005f) {
                    r += warmth * 0.12f
                    g += warmth * 0.02f
                    b -= warmth * 0.12f
                }
                if (abs(tint) > 0.005f) {
                    r += tint * 0.05f
                    g -= tint * 0.09f
                    b += tint * 0.05f
                }

                r = r.coerceIn(0f, 1f)
                g = g.coerceIn(0f, 1f)
                b = b.coerceIn(0f, 1f)

                // 3. Smooth gamma brightness
                if (abs(brightness) > 0.005f) {
                    r = r.pow(gamma)
                    g = g.pow(gamma)
                    b = b.pow(gamma)
                }

                // 4. Shadows, Highlights & Ambience (luminance-aware tone mapping)
                val lum = (0.299f * r + 0.587f * g + 0.114f * b).coerceIn(0f, 1f)
                var toneMul = 1f
                if (abs(shadows) > 0.005f) {
                    val shadowMask = (1f - lum) * (1f - lum)
                    toneMul += shadows * 0.45f * shadowMask
                }
                if (abs(highlights) > 0.005f) {
                    val hiMask = lum * lum
                    toneMul += highlights * 0.35f * hiMask
                }
                if (abs(ambience) > 0.005f) {
                    // Lift deep shadows, softly tame blown highlights, enrich midtone depth
                    val shadowLift = (1f - lum) * (1f - lum) * 0.22f * ambience
                    val midContrast = (lum - 0.5f) * 0.18f * ambience
                    val hiProtect = lum * lum * -0.10f * ambience
                    toneMul += shadowLift + midContrast + hiProtect
                }
                r = (r * toneMul).coerceIn(0f, 1f)
                g = (g * toneMul).coerceIn(0f, 1f)
                b = (b * toneMul).coerceIn(0f, 1f)

                // 5. Contrast around mid-gray
                if (abs(contrast) > 0.005f) {
                    r = ((r - 0.5f) * contrastSlope + 0.5f).coerceIn(0f, 1f)
                    g = ((g - 0.5f) * contrastSlope + 0.5f).coerceIn(0f, 1f)
                    b = ((b - 0.5f) * contrastSlope + 0.5f).coerceIn(0f, 1f)
                }

                // 6. Saturation + Ambience vibrance
                val postLum = 0.299f * r + 0.587f * g + 0.114f * b
                val maxCh = maxOf(r, maxOf(g, b))
                val minCh = minOf(r, minOf(g, b))
                val chroma = maxCh - minCh
                val effSat = satScale + ambience * 0.25f * (1f - chroma)
                if (abs(effSat - 1f) > 0.005f) {
                    r = (postLum + (r - postLum) * effSat).coerceIn(0f, 1f)
                    g = (postLum + (g - postLum) * effSat).coerceIn(0f, 1f)
                    b = (postLum + (b - postLum) * effSat).coerceIn(0f, 1f)
                }

                // 7. Matte film fade
                if (fade > 0.005f) {
                    r = (fadeFloor + r * fadeSpan).coerceIn(0f, 1f)
                    g = (fadeFloor + g * fadeSpan).coerceIn(0f, 1f)
                    b = (fadeFloor + b * fadeSpan).coerceIn(0f, 1f)
                }

                // 8. Radial vignette
                if (hasVignette) {
                    val nx = (x - halfW) * invHalfW
                    val distSq = (nx * nx + nySq) * 0.5f
                    val vigFactor = (1f - vignette * 0.58f * distSq).coerceIn(0.25f, 1f)
                    r *= vigFactor
                    g *= vigFactor
                    b *= vigFactor
                }

                // 9. Deterministic organic film grain
                if (hasGrain) {
                    val seed = ((x * 374761393 + y * 668265263) xor 0x5DEECE66D.toInt())
                    val hash = ((seed xor (seed ushr 13)) * 1274126177)
                    val noise = (((hash and 0xFF) / 255f) - 0.5f) * (grain * 0.14f)
                    r = (r + noise).coerceIn(0f, 1f)
                    g = (g + noise).coerceIn(0f, 1f)
                    b = (b + noise).coerceIn(0f, 1f)
                }

                val ir = (r * 255f + 0.5f).toInt().coerceIn(0, 255)
                val ig = (g * 255f + 0.5f).toInt().coerceIn(0, 255)
                val ib = (b * 255f + 0.5f).toInt().coerceIn(0, 255)
                pixels[idx] = (a shl 24) or (ir shl 16) or (ig shl 8) or ib
            }
        }

        // Pass 2: Spatial Clarity (unsharp mask) & Soft Glow (highlight bloom)
        if ((clarity > 0.01f || glow > 0.01f) && width >= 3 && height >= 3) {
            applySpatialClarityAndGlow(pixels, width, height, clarity, glow)
        }
    }

    private fun applySpatialClarityAndGlow(
        pixels: IntArray,
        w: Int,
        h: Int,
        clarity: Float,
        glow: Float
    ) {
        val total = w * h
        val blurred = IntArray(total)
        val radius = 2
        val div = radius * 2 + 1
        val tmp = IntArray(total)

        // Horizontal box pass
        for (y in 0 until h) {
            val row = y * w
            var rS = 0; var gS = 0; var bS = 0
            for (i in -radius..radius) {
                val p = pixels[row + i.coerceIn(0, w - 1)]
                rS += (p shr 16) and 0xFF
                gS += (p shr 8) and 0xFF
                bS += p and 0xFF
            }
            for (x in 0 until w) {
                tmp[row + x] = ((rS / div) shl 16) or ((gS / div) shl 8) or (bS / div)
                val addP = pixels[row + (x + radius + 1).coerceIn(0, w - 1)]
                val remP = pixels[row + (x - radius).coerceIn(0, w - 1)]
                rS += ((addP shr 16) and 0xFF) - ((remP shr 16) and 0xFF)
                gS += ((addP shr 8) and 0xFF) - ((remP shr 8) and 0xFF)
                bS += (addP and 0xFF) - (remP and 0xFF)
            }
        }

        // Vertical box pass
        for (x in 0 until w) {
            var rS = 0; var gS = 0; var bS = 0
            for (i in -radius..radius) {
                val p = tmp[i.coerceIn(0, h - 1) * w + x]
                rS += (p shr 16) and 0xFF
                gS += (p shr 8) and 0xFF
                bS += p and 0xFF
            }
            for (y in 0 until h) {
                blurred[y * w + x] = ((rS / div) shl 16) or ((gS / div) shl 8) or (bS / div)
                val addP = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                val remP = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
                rS += ((addP shr 16) and 0xFF) - ((remP shr 16) and 0xFF)
                gS += ((addP shr 8) and 0xFF) - ((remP shr 8) and 0xFF)
                bS += (addP and 0xFF) - (remP and 0xFF)
            }
        }

        val sharpGain = clarity * 0.85f
        val glowGain = glow * 0.55f

        for (i in 0 until total) {
            val orig = pixels[i]
            val blur = blurred[i]
            val a = (orig ushr 24) and 0xFF
            var r = (orig shr 16) and 0xFF
            var g = (orig shr 8) and 0xFF
            var b = orig and 0xFF

            val br = (blur shr 16) and 0xFF
            val bg = (blur shr 8) and 0xFF
            val bb = blur and 0xFF

            if (sharpGain > 0.01f) {
                r = (r + ((r - br) * sharpGain).roundToInt()).coerceIn(0, 255)
                g = (g + ((g - bg) * sharpGain).roundToInt()).coerceIn(0, 255)
                b = (b + ((b - bb) * sharpGain).roundToInt()).coerceIn(0, 255)
            }

            if (glowGain > 0.01f) {
                val blurLum = (0.299f * br + 0.587f * bg + 0.114f * bb) / 255f
                val hiBoost = ((blurLum - 0.45f) / 0.55f).coerceIn(0f, 1f) * glowGain
                if (hiBoost > 0f) {
                    r = (r + (br * hiBoost * 0.65f).roundToInt()).coerceIn(0, 255)
                    g = (g + (bg * hiBoost * 0.65f).roundToInt()).coerceIn(0, 255)
                    b = (b + (bb * hiBoost * 0.65f).roundToInt()).coerceIn(0, 255)
                }
            }

            pixels[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
        }
    }
}
