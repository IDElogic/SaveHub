package se.android.savehub.data

import android.content.Context
import android.util.Log
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.jsoup.Jsoup
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Base64

class Repository(private val context: Context) {

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "savehub-db").build()
    }

    // Auth functions
    suspend fun register(username: String, password: String): Boolean {
        Log.d("Repository", "Registering user: $username")
        val existingUser = db.userDao().getUserByUsername(username)
        if (existingUser != null) {
            Log.d("Repository", "User already exists: $username")
            return false
        }
        val hashedPassword = hashPassword(password)
        val user = User(username = username, hashedPassword = hashedPassword)
        db.userDao().insertUser(user)
        Log.d("Repository", "User registered with id: ${user.id}")
        return true
    }

    suspend fun login(username: String, password: String): User? {
        Log.d("Repository", "Logging in user: $username")
        val user = db.userDao().getUserByUsername(username) ?: return null
        if (user.hashedPassword == hashPassword(password)) {
            Log.d("Repository", "Login successful for userId: ${user.id}")
            return user
        }
        Log.d("Repository", "Invalid credentials for user: $username")
        return null
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return Base64.getEncoder().encodeToString(digest)
    }

    // Save web item with metadata
    suspend fun saveWebItem(userId: Long, url: String): SavedItem? = withContext(Dispatchers.IO) {
        try {
            Log.d("Repository", "Saving web item for userId: $userId, url: $url")
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e("Repository", "HTTP request failed: ${response.code}, ${response.message}")
                return@withContext null
            }

            val html = response.body?.string() ?: run {
                Log.e("Repository", "Response body is null")
                return@withContext null
            }
            Log.d("Repository", "Fetched HTML for $url")
            val doc = Jsoup.parse(html)

            val metadata = JSONObject()
            val title = doc.select("meta[property=og:title]").attr("content").ifEmpty { doc.title() }
            val description = doc.select("meta[property=og:description]").attr("content")
            val imageUrl = doc.select("meta[property=og:image]").attr("content")
            metadata.put("title", title)
            metadata.put("description", description)
            metadata.put("imagePath", imageUrl) // Placeholder, no download yet
            Log.d("Repository", "Metadata extracted: $metadata")

            val imagePath = if (imageUrl.isNotEmpty()) {
                Log.d("Repository", "Attempting to download image from: $imageUrl")
                downloadImage(imageUrl)
            } else {
                Log.d("Repository", "No image URL found for: $url")
                null
            }
            metadata.put("imagePath", imagePath ?: "")

            val item = SavedItem(userId = userId, content = url, metadata = metadata.toString())
            db.savedItemDao().insertItem(item)
            Log.d("Repository", "Item saved: $item")
            item
        } catch (e: Exception) {
            Log.e("Repository", "Error saving web item: ${e.message}", e)
            null
        }
    }

    private fun downloadImage(imageUrl: String): String? {
        try {
            Log.d("Repository", "Downloading image from: $imageUrl")
            val client = OkHttpClient()
            val request = Request.Builder().url(imageUrl).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e("Repository", "Image download failed: ${response.code}")
                return null
            }
            val bytes = response.body?.bytes() ?: run {
                Log.e("Repository", "Image response body is null")
                return null
            }
            val file = File(context.filesDir, "thumbnail_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { it.write(bytes) }
            Log.d("Repository", "Image saved to: ${file.absolutePath}")
            return file.absolutePath
        } catch (e: Exception) {
            Log.e("Repository", "Error downloading image: ${e.message}", e)
            return null
        }
    }
    fun getSavedItems(userId: Long) = db.savedItemDao().getItemsForUser(userId)

    suspend fun getItemById(id: Long) = db.savedItemDao().getItemById(id)

    fun searchItems(userId: Long, query: String) = db.savedItemDao().searchItems(userId, query)

    // Debug: Get all items for inspection
    suspend fun getAllItems(): List<SavedItem> {
        Log.d("Repository", "Fetching all items from saved_items")
        return db.savedItemDao().getAllItems()
    }
}
/*import android.content.Context
import android.util.Log
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.jsoup.Jsoup
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest
import java.util.Base64

class Repository(private val context: Context) {

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "savehub-db").build()
    }

    // Auth functions
    /*suspend fun register(username: String, password: String): Boolean {
        val existingUser = db.userDao().getUserByUsername(username)
        if (existingUser != null) return false
        val hashedPassword = hashPassword(password)
        db.userDao().insertUser(User(username = username, hashedPassword = hashedPassword))
        return true
    }*/
    suspend fun register(username: String, password: String): Boolean {
        Log.d("Repository", "Registering user: $username")
        val existingUser = db.userDao().getUserByUsername(username)
        if (existingUser != null) return false
        val hashedPassword = hashPassword(password)
        val user = User(username = username, hashedPassword = hashedPassword)
        db.userDao().insertUser(user)
        Log.d("Repository", "User registered with id: ${user.id}")
        return true
    }

    suspend fun login(username: String, password: String): User? {
        val user = db.userDao().getUserByUsername(username) ?: return null
        if (user.hashedPassword == hashPassword(password)) return user
        return null
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return Base64.getEncoder().encodeToString(digest)
    }

    // Save web item with metadata
    suspend fun saveWebItem(userId: Long, url: String): SavedItem? = withContext(Dispatchers.IO) {
        try {
            Log.d("Repository", "Saving web item for userId: $userId, url: $url")
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e("Repository", "HTTP request failed: ${response.code}")
                return@withContext null
            }

            val html = response.body?.string() ?: return@withContext null
            val doc = Jsoup.parse(html)

            val metadata = JSONObject()
            metadata.put("title", doc.select("meta[property=og:title]").attr("content").ifEmpty { doc.title() })
            metadata.put("description", doc.select("meta[property=og:description]").attr("content"))
            val imageUrl = doc.select("meta[property=og:image]").attr("content")
            val imagePath = if (imageUrl.isNotEmpty()) downloadImage(imageUrl) else null
            metadata.put("imagePath", imagePath)

            val item = SavedItem(userId = userId, content = url, metadata = metadata.toString())
            db.savedItemDao().insertItem(item)
            Log.d("Repository", "Item saved: $item")
            item
        } catch (e: Exception) {
            Log.e("Repository", "Error saving web item: $e")
            null
        }
    }
    /*suspend fun saveWebItem(userId: Long, url: String): SavedItem? = withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val html = response.body?.string() ?: return@withContext null
            val doc = Jsoup.parse(html)

            val metadata = JSONObject()
            metadata.put("title", doc.select("meta[property=og:title]").attr("content").ifEmpty { doc.title() })
            metadata.put("description", doc.select("meta[property=og:description]").attr("content"))
            val imageUrl = doc.select("meta[property=og:image]").attr("content")
            val imagePath = if (imageUrl.isNotEmpty()) downloadImage(imageUrl) else null // Future: implement downloadImage to save thumbnail locally
            metadata.put("imagePath", imagePath)

            val item = SavedItem(userId = userId, content = url, metadata = metadata.toString())
            db.savedItemDao().insertItem(item)
            item
        } catch (e: Exception) {
            null // Handle network errors
        }*/


    private fun downloadImage(imageUrl: String): String? {
        // Implement image download to internal storage and return path
        // For simplicity, skip actual download for now; return imageUrl as placeholder
        // Future: Use OkHttp to download and save to filesDir
        return imageUrl
    }

    fun getSavedItems(userId: Long) = db.savedItemDao().getItemsForUser(userId)

    suspend fun getItemById(id: Long) = db.savedItemDao().getItemById(id)

    fun searchItems(userId: Long, query: String) = db.savedItemDao().searchItems(userId, query)

    // Future payment integration: Check if user is premium
    // suspend fun isPremium(userId: Long): Boolean {
    //     val user = db.userDao().getUserById(userId)
    //     return user?.role == "premium"
    // }

    // Future module extension: Add functions for todo/note saving
}*/