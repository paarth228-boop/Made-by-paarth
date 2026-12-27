package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DownloadEntity::class,
        WatchlistEntity::class,
        PlaybackProgressEntity::class,
        StremioAddonEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CineRoamDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun playbackProgressDao(): PlaybackProgressDao
    abstract fun stremioAddonDao(): StremioAddonDao

    companion object {
        @Volatile
        private var INSTANCE: CineRoamDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `stremio_addons` (
                        `manifestUrl` TEXT NOT NULL,
                        `baseUrl` TEXT NOT NULL,
                        `addonId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `version` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `logoUrl` TEXT,
                        `typesCsv` TEXT NOT NULL,
                        `resourcesCsv` TEXT NOT NULL,
                        `catalogsJson` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `installedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`manifestUrl`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CineRoamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineRoamDatabase::class.java,
                    "cineroam.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
