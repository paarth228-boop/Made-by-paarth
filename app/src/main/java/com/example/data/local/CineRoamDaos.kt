package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY COALESCE(completedAtMs, 0) DESC, movieId ASC")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads")
    suspend fun getAllOnce(): List<DownloadEntity>

    @Query("SELECT * FROM downloads WHERE movieId = :movieId LIMIT 1")
    suspend fun getById(movieId: String): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadEntity)

    @Query("DELETE FROM downloads WHERE movieId = :movieId")
    suspend fun deleteById(movieId: String)

    @Query("DELETE FROM downloads")
    suspend fun deleteAll()
}

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist ORDER BY addedAtMs DESC")
    fun observeAll(): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(entity: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    suspend fun remove(movieId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE movieId = :movieId)")
    suspend fun contains(movieId: String): Boolean
}

@Dao
interface PlaybackProgressDao {
    @Query("SELECT * FROM playback_progress ORDER BY updatedAtMs DESC")
    fun observeAll(): Flow<List<PlaybackProgressEntity>>

    @Query("SELECT * FROM playback_progress WHERE movieId = :movieId LIMIT 1")
    suspend fun getById(movieId: String): PlaybackProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PlaybackProgressEntity)

    @Query("DELETE FROM playback_progress WHERE movieId = :movieId")
    suspend fun deleteById(movieId: String)
}

@Dao
interface StremioAddonDao {
    @Query("SELECT * FROM stremio_addons ORDER BY installedAtMs DESC")
    fun observeAll(): Flow<List<StremioAddonEntity>>

    @Query("SELECT * FROM stremio_addons")
    suspend fun getAllOnce(): List<StremioAddonEntity>

    @Query("SELECT * FROM stremio_addons WHERE manifestUrl = :manifestUrl LIMIT 1")
    suspend fun getByManifestUrl(manifestUrl: String): StremioAddonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StremioAddonEntity)

    @Query("UPDATE stremio_addons SET isEnabled = :enabled WHERE manifestUrl = :manifestUrl")
    suspend fun setEnabled(manifestUrl: String, enabled: Boolean)

    @Query("DELETE FROM stremio_addons WHERE manifestUrl = :manifestUrl")
    suspend fun deleteByManifestUrl(manifestUrl: String)
}
