package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedMatchEntity::class,
        PredictionRecordEntity::class,
        FavoriteTeamEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MatchIqDatabase : RoomDatabase() {
    abstract fun matchIqDao(): MatchIqDao

    companion object {
        @Volatile
        private var INSTANCE: MatchIqDatabase? = null

        fun getInstance(context: Context): MatchIqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MatchIqDatabase::class.java,
                    "matchiq_analytics.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
