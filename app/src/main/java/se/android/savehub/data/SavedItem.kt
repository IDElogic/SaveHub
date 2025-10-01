package se.android.savehub.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONObject

@Entity(tableName = "saved_items")
data class SavedItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String = "web", // Future: "text", "photo", "list", "todo", "note"
    val content: String, // URL for web
    val metadata: String? = null, // JSON for metadata {title, description, imagePath}
    val timestamp: Long = System.currentTimeMillis()
)