package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LearnedItemEntity::class, GameScoreEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LittleGeniusDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: LittleGeniusDatabase? = null

        fun getInstance(context: Context): LittleGeniusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LittleGeniusDatabase::class.java,
                    "little_genius_progress.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
