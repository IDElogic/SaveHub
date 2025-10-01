package se.android.savehub.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val hashedPassword: String,
    val role: String = "free" // For future payment system: "free" or "premium"
)