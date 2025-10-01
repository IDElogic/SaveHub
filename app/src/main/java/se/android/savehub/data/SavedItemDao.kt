package se.android.savehub.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedItemDao {
    @Insert
    suspend fun insertItem(item: SavedItem)

    @Query("SELECT * FROM saved_items WHERE userId = :userId ORDER BY timestamp DESC")
    fun getItemsForUser(userId: Long): Flow<List<SavedItem>>

    @Query("SELECT * FROM saved_items WHERE id = :id")
    suspend fun getItemById(id: Long): SavedItem?

    @Query("SELECT * FROM saved_items WHERE userId = :userId AND (content LIKE '%' || :query || '%' OR metadata LIKE '%' || :query || '%')")
    fun searchItems(userId: Long, query: String): Flow<List<SavedItem>>

    @Query("SELECT * FROM saved_items")
    suspend fun getAllItems(): List<SavedItem>
}