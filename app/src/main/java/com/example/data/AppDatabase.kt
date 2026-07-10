package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.models.CommentEntity
import com.example.data.models.ReelEntity
import com.example.data.models.WalletTransaction

@Database(
    entities = [ReelEntity::class, CommentEntity::class, WalletTransaction::class],
    version = 2, // Upgraded version to reflect new transaction entity
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reelDao(): ReelDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shortplay_database" // Rebranded database name
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
