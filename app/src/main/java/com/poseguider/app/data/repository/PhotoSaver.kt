package com.poseguider.app.data.repository

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream

class PhotoSaver(private val context: Context) {

    /**
     * Atomically saves photo bytes to device MediaStore under Pictures/PoseCamera.
     * Requires ZERO runtime storage permissions on Android 10+ (API 29+).
     *
     * @param imageBytes Full-resolution JPEG image byte array
     * @return Saved content URI or null if write failed
     */
    suspend fun savePhoto(imageBytes: ByteArray): Uri? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val filename = "PoseCamera_${System.currentTimeMillis()}.jpg"

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PoseCamera")
                put(MediaStore.Images.Media.IS_PENDING, 1) // Atomic flag: hidden from gallery until complete
            }
        }

        val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val itemUri = resolver.insert(collectionUri, contentValues) ?: return@withContext null

        try {
            val outputStream: OutputStream? = resolver.openOutputStream(itemUri)
            outputStream?.use { stream ->
                stream.write(imageBytes)
                stream.flush()
            }

            // Clear IS_PENDING flag to publish the photo into Google Photos / Gallery
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(itemUri, contentValues, null, null)
            }

            itemUri
        } catch (e: Exception) {
            // Clean up partial file on error
            resolver.delete(itemUri, null, null)
            null
        }
    }
}
