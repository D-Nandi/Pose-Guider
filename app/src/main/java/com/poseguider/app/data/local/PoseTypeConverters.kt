package com.poseguider.app.data.local

import androidx.room.TypeConverter
import com.poseguider.app.domain.model.LandmarkPoint
import org.json.JSONArray
import org.json.JSONObject

class PoseTypeConverters {

    @TypeConverter
    fun fromLandmarkList(landmarks: List<LandmarkPoint>): String {
        val array = JSONArray()
        for (pt in landmarks) {
            val obj = JSONObject().apply {
                put("index", pt.index)
                put("name", pt.name)
                put("x", pt.x.toDouble())
                put("y", pt.y.toDouble())
                put("z", pt.z.toDouble())
                put("visibility", pt.visibility.toDouble())
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toLandmarkList(jsonString: String): List<LandmarkPoint> {
        if (jsonString.isBlank()) return emptyList()
        val list = mutableListOf<LandmarkPoint>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    LandmarkPoint(
                        index = obj.getInt("index"),
                        name = obj.optString("name", ""),
                        x = obj.getDouble("x").toFloat(),
                        y = obj.getDouble("y").toFloat(),
                        z = obj.optDouble("z", 0.0).toFloat(),
                        visibility = obj.optDouble("visibility", 1.0).toFloat()
                    )
                )
            }
        } catch (_: Exception) {
            // Graceful return on corrupt string
        }
        return list
    }
}
