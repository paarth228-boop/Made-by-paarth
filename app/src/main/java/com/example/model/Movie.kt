package com.example.model

import androidx.annotation.DrawableRes

enum class MovieCategory(val label: String) {
    ALL("All"),
    SCI_FI("Sci-Fi"),
    ADVENTURE("Adventure"),
    MYSTERY("Mystery"),
    ANIMATION("Animation"),
    ACTION("Action"),
    DOCUMENTARY("Travel & Docs")
}

enum class DownloadQuality(
    val id: String,
    val label: String,
    val resolution: String,
    val description: String
) {
    COMPACT("compact", "Compact", "480p", "Smallest file size for long trips"),
    STANDARD("standard", "Standard", "720p", "Balanced crispness & storage"),
    HIGH("high", "HD", "1080p", "Best visual quality on tablets & TV")
}

enum class DownloadStatus {
    NOT_DOWNLOADED,
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED
}

data class Movie(
    val id: String,
    val title: String,
    val tagline: String,
    val synopsis: String,
    val year: Int,
    val durationMinutes: Int,
    val rating: String,
    val qualityLabel: String,
    val matchScore: Int,
    val categories: List<MovieCategory>,
    val director: String,
    val castMembers: String,
    val videoUrl: String,
    val posterUrl: String?,
    @DrawableRes val fallbackPosterRes: Int,
    val estimatedSizeMb: Int,
    val isFeatured: Boolean = false,
    val isTravelPick: Boolean = false,
    val audioInfo: String = "English • Stereo",
    val subtitleInfo: String = "English CC"
) {
    val durationFormatted: String
        get() = if (durationMinutes >= 60) {
            val h = durationMinutes / 60
            val m = durationMinutes % 60
            if (m == 0) "${h}h" else "${h}h ${m}m"
        } else {
            "${durationMinutes}m"
        }

    val primaryCategory: MovieCategory
        get() = categories.firstOrNull() ?: MovieCategory.ADVENTURE
}

data class DownloadInfo(
    val movieId: String,
    val status: DownloadStatus,
    val localPath: String? = null,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val quality: DownloadQuality = DownloadQuality.STANDARD,
    val completedAtMs: Long? = null,
    val errorMessage: String? = null
) {
    val progress: Float
        get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val isAvailableOffline: Boolean
        get() = status == DownloadStatus.COMPLETED && !localPath.isNullOrBlank()
}

data class PlaybackProgressInfo(
    val movieId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMs: Long
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val remainingMinutes: Int
        get() {
            val remMs = (durationMs - positionMs).coerceAtLeast(0L)
            return ((remMs + 59_999L) / 60_000L).toInt()
        }
}

data class StorageStats(
    val downloadsUsedBytes: Long = 0L,
    val deviceFreeBytes: Long = 0L,
    val deviceTotalBytes: Long = 1L
) {
    val otherUsedBytes: Long
        get() = (deviceTotalBytes - deviceFreeBytes - downloadsUsedBytes).coerceAtLeast(0L)
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(java.util.Locale.US, "%.1f GB", gb)
        mb >= 10.0 -> String.format(java.util.Locale.US, "%.0f MB", mb)
        mb >= 0.1 -> String.format(java.util.Locale.US, "%.1f MB", mb)
        else -> String.format(java.util.Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    }
}
