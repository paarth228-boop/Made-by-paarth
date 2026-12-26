package com.example.data.download

import android.content.Context
import android.os.StatFs
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadEntity
import com.example.data.network.NetworkMonitor
import com.example.model.DownloadInfo
import com.example.model.DownloadQuality
import com.example.model.DownloadStatus
import com.example.model.Movie
import com.example.model.StorageStats
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

sealed class DownloadStartResult {
    data object Started : DownloadStartResult()
    data object BlockedByWifiOnly : DownloadStartResult()
    data object Offline : DownloadStartResult()
    data object AlreadyCompleted : DownloadStartResult()
}

class OfflineDownloadManager(
    private val context: Context,
    private val downloadDao: DownloadDao,
    private val networkMonitor: NetworkMonitor
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val downloadsDir: File by lazy {
        File(context.filesDir, "downloads").apply { mkdirs() }
    }

    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val liveSpeeds = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val _storageStats = MutableStateFlow(computeStorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    val downloadsMap: StateFlow<Map<String, DownloadInfo>> = combine(
        downloadDao.observeAll(),
        liveSpeeds
    ) { entities, speeds ->
        entities.associate { entity ->
            val parsedStatus = runCatching { DownloadStatus.valueOf(entity.status) }
                .getOrDefault(DownloadStatus.NOT_DOWNLOADED)
            val parsedQuality = DownloadQuality.entries.firstOrNull { it.id == entity.quality }
                ?: DownloadQuality.STANDARD
            val safePath = entity.localPath?.takeIf { path -> File(path).exists() }
            val effectiveStatus = if (parsedStatus == DownloadStatus.COMPLETED && safePath == null) {
                DownloadStatus.NOT_DOWNLOADED
            } else {
                parsedStatus
            }
            entity.movieId to DownloadInfo(
                movieId = entity.movieId,
                status = effectiveStatus,
                localPath = safePath,
                bytesDownloaded = entity.bytesDownloaded,
                totalBytes = entity.totalBytes,
                speedBytesPerSec = speeds[entity.movieId] ?: 0L,
                quality = parsedQuality,
                completedAtMs = entity.completedAtMs,
                errorMessage = entity.errorMessage
            )
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = emptyMap()
    )

    init {
        scope.launch {
            reconcileWithDisk()
            refreshStorageStats()
        }
    }

    private suspend fun reconcileWithDisk() {
        val entities = downloadDao.getAllOnce()
        for (entity in entities) {
            when (entity.status) {
                DownloadStatus.DOWNLOADING.name, DownloadStatus.QUEUED.name -> {
                    val partFile = getPartFile(entity.movieId)
                    downloadDao.upsert(
                        entity.copy(
                            status = DownloadStatus.PAUSED.name,
                            bytesDownloaded = if (partFile.exists()) partFile.length() else entity.bytesDownloaded
                        )
                    )
                }
                DownloadStatus.COMPLETED.name -> {
                    val path = entity.localPath
                    if (path.isNullOrBlank() || !File(path).exists()) {
                        downloadDao.deleteById(entity.movieId)
                    }
                }
            }
        }
    }

    fun startOrResumeDownload(
        movie: Movie,
        quality: DownloadQuality,
        wifiOnly: Boolean
    ): DownloadStartResult {
        val finalFile = getFinalFile(movie.id)
        if (finalFile.exists() && finalFile.length() > 0L) {
            return DownloadStartResult.AlreadyCompleted
        }

        val network = networkMonitor.currentNetworkState()
        if (!network.isConnected) {
            return DownloadStartResult.Offline
        }
        if (wifiOnly && !network.isWifi) {
            return DownloadStartResult.BlockedByWifiOnly
        }

        if (activeJobs[movie.id]?.isActive == true) {
            return DownloadStartResult.Started
        }

        val job = scope.launch {
            performDownload(movie, quality)
        }
        activeJobs[movie.id] = job
        job.invokeOnCompletion {
            activeJobs.remove(movie.id, job)
            liveSpeeds.update { it - movie.id }
            refreshStorageStats()
        }
        return DownloadStartResult.Started
    }

    private suspend fun performDownload(movie: Movie, quality: DownloadQuality) {
        val partFile = getPartFile(movie.id)
        val finalFile = getFinalFile(movie.id)
        var existingBytes = if (partFile.exists()) partFile.length() else 0L

        downloadDao.upsert(
            DownloadEntity(
                movieId = movie.id,
                status = DownloadStatus.DOWNLOADING.name,
                bytesDownloaded = existingBytes,
                totalBytes = (movie.estimatedSizeMb * 1024L * 1024L),
                quality = quality.id,
                errorMessage = null
            )
        )

        try {
            val requestBuilder = Request.Builder()
                .url(movie.videoUrl)
                .header("User-Agent", "CineRoam/1.0 (Android; OfflineDownloadManager)")
            if (existingBytes > 0L) {
                requestBuilder.addHeader("Range", "bytes=$existingBytes-")
            }
            val call = client.newCall(requestBuilder.build())
            call.execute().use { response ->
                val supportsResume = response.code == 206 && existingBytes > 0L
                if (!response.isSuccessful && response.code != 206) {
                    if (response.code == 416 && existingBytes > 0L) {
                        // Range not satisfiable; start cleanly
                        partFile.delete()
                        existingBytes = 0L
                    } else {
                        throw IllegalStateException("Server returned HTTP ${response.code}")
                    }
                }

                val body = response.body ?: throw IllegalStateException("Empty response body")
                val contentLength = body.contentLength()
                val totalBytes = when {
                    supportsResume && contentLength > 0L -> existingBytes + contentLength
                    contentLength > 0L -> contentLength
                    else -> movie.estimatedSizeMb * 1024L * 1024L
                }

                val append = supportsResume
                if (!append && partFile.exists()) {
                    partFile.delete()
                    existingBytes = 0L
                }

                var downloaded = existingBytes
                var lastPersistMs = System.currentTimeMillis()
                var lastSampleMs = lastPersistMs
                var lastSampleBytes = downloaded

                val buffer = ByteArray(32 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(partFile, append).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            val now = System.currentTimeMillis()
                            if (now - lastPersistMs >= 250L) {
                                val elapsedSec = ((now - lastSampleMs).coerceAtLeast(1L)) / 1000.0
                                val speed = ((downloaded - lastSampleBytes) / elapsedSec).toLong().coerceAtLeast(0L)
                                lastSampleMs = now
                                lastSampleBytes = downloaded
                                lastPersistMs = now

                                liveSpeeds.update { it + (movie.id to speed) }
                                downloadDao.upsert(
                                    DownloadEntity(
                                        movieId = movie.id,
                                        status = DownloadStatus.DOWNLOADING.name,
                                        bytesDownloaded = downloaded,
                                        totalBytes = totalBytes.coerceAtLeast(downloaded),
                                        quality = quality.id
                                    )
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (finalFile.exists()) finalFile.delete()
                val renamed = partFile.renameTo(finalFile)
                if (!renamed) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }

                val finalSize = finalFile.length()
                downloadDao.upsert(
                    DownloadEntity(
                        movieId = movie.id,
                        status = DownloadStatus.COMPLETED.name,
                        localPath = finalFile.absolutePath,
                        bytesDownloaded = finalSize,
                        totalBytes = finalSize,
                        quality = quality.id,
                        completedAtMs = System.currentTimeMillis(),
                        errorMessage = null
                    )
                )
            }
        } catch (_: CancellationException) {
            val currentBytes = if (partFile.exists()) partFile.length() else existingBytes
            val existingEntity = downloadDao.getById(movie.id)
            if (existingEntity != null) {
                downloadDao.upsert(
                    existingEntity.copy(
                        status = DownloadStatus.PAUSED.name,
                        bytesDownloaded = currentBytes
                    )
                )
            }
        } catch (e: Exception) {
            val currentBytes = if (partFile.exists()) partFile.length() else existingBytes
            downloadDao.upsert(
                DownloadEntity(
                    movieId = movie.id,
                    status = DownloadStatus.FAILED.name,
                    bytesDownloaded = currentBytes,
                    totalBytes = (movie.estimatedSizeMb * 1024L * 1024L).coerceAtLeast(currentBytes),
                    quality = quality.id,
                    errorMessage = e.message?.take(80) ?: "Connection interrupted"
                )
            )
        } finally {
            liveSpeeds.update { it - movie.id }
            refreshStorageStats()
        }
    }

    fun pauseDownload(movieId: String) {
        activeJobs[movieId]?.cancel()
        scope.launch {
            val existing = downloadDao.getById(movieId) ?: return@launch
            if (existing.status == DownloadStatus.DOWNLOADING.name || existing.status == DownloadStatus.QUEUED.name) {
                val partFile = getPartFile(movieId)
                downloadDao.upsert(
                    existing.copy(
                        status = DownloadStatus.PAUSED.name,
                        bytesDownloaded = if (partFile.exists()) partFile.length() else existing.bytesDownloaded
                    )
                )
            }
        }
    }

    fun cancelDownload(movieId: String) {
        activeJobs[movieId]?.cancel()
        scope.launch {
            getPartFile(movieId).delete()
            getFinalFile(movieId).delete()
            downloadDao.deleteById(movieId)
            refreshStorageStats()
        }
    }

    suspend fun deleteDownload(movieId: String): Long = withContext(Dispatchers.IO) {
        activeJobs[movieId]?.cancel()
        activeJobs.remove(movieId)
        val finalFile = getFinalFile(movieId)
        val partFile = getPartFile(movieId)
        val freed = (if (finalFile.exists()) finalFile.length() else 0L) +
            (if (partFile.exists()) partFile.length() else 0L)
        finalFile.delete()
        partFile.delete()
        downloadDao.deleteById(movieId)
        refreshStorageStats()
        freed
    }

    suspend fun clearAllDownloads(): Long = withContext(Dispatchers.IO) {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        var freed = 0L
        downloadsDir.listFiles()?.forEach { file ->
            freed += file.length()
            file.delete()
        }
        downloadDao.deleteAll()
        refreshStorageStats()
        freed
    }

    fun getLocalFileIfReady(movieId: String): File? {
        val file = getFinalFile(movieId)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun refreshStorageStats() {
        _storageStats.value = computeStorageStats()
    }

    private fun computeStorageStats(): StorageStats {
        val usedByApp = downloadsDir.listFiles()?.sumOf { it.length() } ?: 0L
        return try {
            val stat = StatFs(context.filesDir.absolutePath)
            val free = stat.availableBytes
            val total = stat.totalBytes.coerceAtLeast(1L)
            StorageStats(
                downloadsUsedBytes = usedByApp,
                deviceFreeBytes = free,
                deviceTotalBytes = total
            )
        } catch (_: Exception) {
            StorageStats(
                downloadsUsedBytes = usedByApp,
                deviceFreeBytes = 0L,
                deviceTotalBytes = 1L
            )
        }
    }

    private fun getFinalFile(movieId: String): File = File(downloadsDir, "$movieId.mp4")
    private fun getPartFile(movieId: String): File = File(downloadsDir, "$movieId.mp4.part")
}
