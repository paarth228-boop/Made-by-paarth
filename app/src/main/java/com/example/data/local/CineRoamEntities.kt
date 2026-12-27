package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val movieId: String,
    val status: String,
    val localPath: String? = null,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val quality: String = "standard",
    val completedAtMs: Long? = null,
    val errorMessage: String? = null
)

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val movieId: String,
    val addedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "playback_progress")
data class PlaybackProgressEntity(
    @PrimaryKey val movieId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "stremio_addons")
data class StremioAddonEntity(
    @PrimaryKey val manifestUrl: String,
    val baseUrl: String,
    val addonId: String,
    val name: String,
    val version: String,
    val description: String,
    val logoUrl: String? = null,
    val typesCsv: String = "",
    val resourcesCsv: String = "",
    val catalogsJson: String = "[]",
    val isEnabled: Boolean = true,
    val installedAtMs: Long = System.currentTimeMillis()
)
