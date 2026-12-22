package com.poseguider.app.data.local

import android.content.Context
import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.domain.model.PoseGuide
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

class AssetPoseDataSource(private val context: Context) {

    fun loadBundledPoses(category: String): List<PoseGuide> {
        val assetDir = "poses/$category"
        val poses = mutableListOf<PoseGuide>()

        try {
            val fileList = context.assets.list(assetDir) ?: emptyArray()
            for (filename in fileList) {
                if (filename.endsWith(".json")) {
                    val fullPath = "$assetDir/$filename"
                    val jsonContent = readAssetFile(fullPath)
                    parsePoseGuide(jsonContent)?.let { poses.add(it) }
                }
            }
        } catch (_: Exception) {
            // Graceful fallback if asset category folder is empty
        }

        return poses
    }

    private fun readAssetFile(path: String): String {
        return context.assets.open(path).use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
        }
    }

    private fun parsePoseGuide(jsonString: String): PoseGuide? {
        return try {
            val obj = JSONObject(jsonString)
            val landmarksArray = obj.optJSONArray("landmarks")
            val landmarks = mutableListOf<LandmarkPoint>()

            if (landmarksArray != null) {
                for (i in 0 until landmarksArray.length()) {
                    val item = landmarksArray.getJSONObject(i)
                    landmarks.add(
                        LandmarkPoint(
                            index = item.getInt("index"),
                            name = item.optString("name", ""),
                            x = item.getDouble("x").toFloat(),
                            y = item.getDouble("y").toFloat(),
                            z = item.optDouble("z", 0.0).toFloat(),
                            visibility = item.optDouble("visibility", 1.0).toFloat()
                        )
                    )
                }
            }

            PoseGuide(
                id = obj.getString("id"),
                title = obj.getString("title"),
                category = obj.getString("category"),
                framingHint = obj.optString("framingHint", "✨ match the guide outline"),
                aspectRatio = obj.optString("aspectRatio", "9:16"),
                landmarks = landmarks,
                vectorSvgPath = obj.optString("vectorSvgPath", ""),
                referenceImagePath = null,
                isCustom = false
            )
        } catch (_: Exception) {
            null
        }
    }
}
