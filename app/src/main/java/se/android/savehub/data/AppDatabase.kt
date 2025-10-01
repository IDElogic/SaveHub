package se.android.savehub.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [User::class, SavedItem::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun savedItemDao(): SavedItemDao

    // Future extension: Add tables for todo or note modules here, e.g., @Entity for TodoItem
}