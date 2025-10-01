package se.android.savehub.data

import androidx.room.TypeConverter
import org.json.JSONObject

class Converters {
    @TypeConverter
    fun fromJson(json: String?): JSONObject? {
        return json?.let { JSONObject(it) }
    }

    @TypeConverter
    fun toJson(jsonObject: JSONObject?): String? {
        return jsonObject?.toString()
    }
}