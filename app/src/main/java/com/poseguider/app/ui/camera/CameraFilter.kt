package com.poseguider.app.ui.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import androidx.compose.ui.graphics.Color
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/**
 * Curated viral photo color filter presets using 4x5 Android ColorMatrix transforms.
 * Applied both live on the CameraX TextureView preview and baked into captured JPEGs.
 */
enum class CameraFilter(
    val displayName: String,
    val swatchStart: Color,
    val swatchEnd: Color,
    val matrixValues: FloatArray?
) {
    ORIGINAL(
        displayName = "Original",
        swatchStart = Color(0xFFFFFFFF),
        swatchEnd = Color(0xFFD0C7D5),
        matrixValues = null
    ),
    KODAK_GOLD(
        displayName = "Kodak Gold",
        swatchStart = Color(0xFFFFC857),
        swatchEnd = Color(0xFFE9724C),
        matrixValues = floatArrayOf(
            1.14f, 0.04f, -0.02f, 0f, 10f,
            0.02f, 1.04f, -0.02f, 0f, 4f,
            -0.04f, 0.00f, 0.84f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    FUJI_CLASSIC(
        displayName = "Fuji Classic",
        swatchStart = Color(0xFF56CFE1),
        swatchEnd = Color(0xFF48BFE3),
        matrixValues = floatArrayOf(
            0.94f, 0.03f, 0.02f, 0f, 4f,
            0.00f, 1.06f, 0.04f, 0f, 4f,
            0.02f, 0.04f, 1.02f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    SEOUL_CAFE(
        displayName = "Seoul Café",
        swatchStart = Color(0xFFFFE5EC),
        swatchEnd = Color(0xFFFFC2D1),
        matrixValues = floatArrayOf(
            1.04f, 0.04f, 0.02f, 0f, 14f,
            0.02f, 1.02f, 0.02f, 0f, 12f,
            0.00f, 0.02f, 0.96f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    GOLDEN_HOUR(
        displayName = "Golden Hour",
        swatchStart = Color(0xFFFF9E00),
        swatchEnd = Color(0xFFFF5400),
        matrixValues = floatArrayOf(
            1.20f, 0.05f, 0.00f, 0f, 12f,
            0.02f, 1.06f, -0.02f, 0f, 4f,
            -0.06f, 0.00f, 0.78f, 0f, -10f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    Y2K_FLASH(
        displayName = "Y2K Flash",
        swatchStart = Color(0xFF72EFDD),
        swatchEnd = Color(0xFFFF2D7A),
        matrixValues = floatArrayOf(
            1.24f, -0.06f, -0.04f, 0f, -12f,
            -0.04f, 1.20f, -0.04f, 0f, -10f,
            -0.02f, -0.02f, 1.26f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    TEAL_ORANGE(
        displayName = "Teal & Orange",
        swatchStart = Color(0xFF00B4D8),
        swatchEnd = Color(0xFFFF7B00),
        matrixValues = floatArrayOf(
            1.16f, -0.04f, -0.08f, 0f, 6f,
            -0.02f, 1.04f, 0.02f, 0f, 0f,
            -0.08f, 0.06f, 1.12f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    MOODY_MATTE(
        displayName = "Moody Matte",
        swatchStart = Color(0xFF6C757D),
        swatchEnd = Color(0xFF343A40),
        matrixValues = floatArrayOf(
            0.84f, 0.08f, 0.08f, 0f, 14f,
            0.06f, 0.86f, 0.08f, 0f, 14f,
            0.06f, 0.08f, 0.90f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    ROSE_BLUSH(
        displayName = "Rose Blush",
        swatchStart = Color(0xFFFF70A6),
        swatchEnd = Color(0xFFFF9770),
        matrixValues = floatArrayOf(
            1.12f, 0.04f, 0.04f, 0f, 10f,
            0.00f, 0.96f, 0.02f, 0f, 4f,
            0.04f, 0.02f, 1.06f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    BW_NOIR(
        displayName = "B&W Noir",
        swatchStart = Color(0xFFE9ECEF),
        swatchEnd = Color(0xFF212529),
        matrixValues = floatArrayOf(
            0.38f, 0.72f, 0.14f, 0f, -18f,
            0.38f, 0.72f, 0.14f, 0f, -18f,
            0.38f, 0.72f, 0.14f, 0f, -18f,
            0f, 0f, 0f, 1f, 0f
        )
    );

    fun toColorMatrix(): ColorMatrix? = matrixValues?.let { ColorMatrix(it) }
}

/**
 * Applies the selected [CameraFilter] permanently to captured JPEG bytes,
 * preserving EXIF orientation.
 */
fun applyFilterToCapturedJpeg(jpegBytes: ByteArray, filter: CameraFilter): ByteArray {
    val matrixValues = filter.matrixValues ?: return jpegBytes
    return try {
        val orientation = readExifOrientation(jpegBytes)
        val decoded = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size) ?: return jpegBytes
        val oriented = rotateBitmapByExif(decoded, orientation)

        val output = Bitmap.createBitmap(oriented.width, oriented.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(matrixValues))
        }
        canvas.drawBitmap(oriented, 0f, 0f, paint)

        val outStream = ByteArrayOutputStream()
        output.compress(Bitmap.CompressFormat.JPEG, 95, outStream)

        if (oriented !== decoded) oriented.recycle()
        decoded.recycle()
        output.recycle()

        outStream.toByteArray()
    } catch (_: Exception) {
        jpegBytes
    }
}

fun readExifOrientation(jpegBytes: ByteArray): Int {
    return try {
        ByteArrayInputStream(jpegBytes).use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }
}

fun rotateBitmapByExif(bitmap: Bitmap, orientation: Int): Bitmap {
    val m = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            m.postRotate(90f)
            m.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            m.postRotate(270f)
            m.postScale(-1f, 1f)
        }
        else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
}
