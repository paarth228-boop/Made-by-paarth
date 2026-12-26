package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DownloadEntity::class,
        WatchlistEntity::class,
        PlaybackProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CineRoamDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun playbackProgressDao(): PlaybackProgressDao

    companion object {
        @Volatile
        private var INSTANCE: CineRoamDatabase? = null

        fun getInstance(context: Context): CineRoamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineRoamDatabase::class.java,
                    "cineroam.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
