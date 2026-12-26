package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DownloadInfo
import com.example.model.DownloadQuality
import com.example.model.DownloadStatus
import com.example.model.Movie
import com.example.model.StorageStats
import com.example.model.formatBytes
import com.example.ui.CineRoamUiState
import com.example.ui.components.CastActionButton
import com.example.ui.components.MoviePosterImage
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.HighestSurface
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.TravelEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun DownloadsScreen(
    uiState: CineRoamUiState,
    onPlayMovie: (Movie) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onStartDownload: (Movie) -> Unit,
    onPauseDownload: (String) -> Unit,
    onCancelDownload: (String) -> Unit,
    onDeleteDownload: (Movie) -> Unit,
    onClearAllDownloads: () -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onQualityChange: (DownloadQuality) -> Unit,
    onCastMovie: (Movie) -> Unit,
    onOpenCast: () -> Unit,
    onBrowseMovies: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDeleteMovie by remember { mutableStateOf<Movie?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    val activeDownloads = uiState.activeDownloads
    val completedDownloads = uiState.completedDownloads
    val quickGrabMovies = remember(uiState.movies, uiState.downloads) {
        uiState.movies
            .filter { uiState.downloads[it.id]?.status !in listOf(DownloadStatus.COMPLETED, DownloadStatus.DOWNLOADING) }
            .sortedBy { it.estimatedSizeMb }
            .take(6)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Downloads",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${completedDownloads.size} saved offline • ${formatBytes(uiState.storageStats.downloadsUsedBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (completedDownloads.isNotEmpty() || activeDownloads.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearAllDialog = true },
                            modifier = Modifier.testTag("downloads_clear_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Clear all downloads",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    CastActionButton(
                        isConnected = uiState.castState.isConnected,
                        onClick = onOpenCast
                    )
                }
            }
        }

        // Device Storage Meter Card
        item(key = "storage_card") {
            StorageMeterCard(
                stats = uiState.storageStats,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Travel Download Preferences Card
        item(key = "prefs_card") {
            TravelSettingsCard(
                wifiOnly = uiState.preferences.wifiOnlyDownloads,
                quality = uiState.preferences.downloadQuality,
                onWifiOnlyChange = onWifiOnlyChange,
                onQualityChange = onQualityChange,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Active Downloads Queue
        if (activeDownloads.isNotEmpty()) {
            item(key = "active_header") {
                Text(
                    text = "IN PROGRESS (${activeDownloads.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            items(activeDownloads, key = { "active_${it.first.id}" }) { (movie, info) ->
                ActiveDownloadRow(
                    movie = movie,
                    info = info,
                    onPause = { onPauseDownload(movie.id) },
                    onResume = { onStartDownload(movie) },
                    onCancel = { onCancelDownload(movie.id) },
                    onClick = { onMovieClick(movie) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            item(key = "active_spacer") {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        // Completed / Saved Offline Section
        item(key = "saved_header") {
            Text(
                text = "SAVED FOR OFFLINE (${completedDownloads.size})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        if (completedDownloads.isEmpty() && activeDownloads.isEmpty()) {
            item(key = "empty_state") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlightTakeoff,
                                contentDescription = null,
                                tint = CinemaCrimson,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No offline movies yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Save movies directly to your device storage so you can watch on flights, trains, and road trips with zero data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onBrowseMovies,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("downloads_browse_button")
                        ) {
                            Text("Browse Movies", color = Color.White)
                        }
                    }
                }
            }
        } else if (completedDownloads.isEmpty()) {
            item(key = "no_completed_yet") {
                Text(
                    text = "Your active downloads will appear here once finished.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        } else {
            items(completedDownloads, key = { "done_${it.first.id}" }) { (movie, info) ->
                CompletedDownloadRow(
                    movie = movie,
                    info = info,
                    onPlayOffline = { onPlayMovie(movie) },
                    onCast = { onCastMovie(movie) },
                    onDeleteRequest = { pendingDeleteMovie = movie },
                    onOpenDetails = { onMovieClick(movie) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Quick-grab small downloads ideal for travelers
        if (quickGrabMovies.isNotEmpty()) {
            item(key = "quick_grab") {
                Spacer(modifier = Modifier.height(26.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Quick Downloads for Your Trip",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Lightest files ready to save in seconds",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(quickGrabMovies, key = { "qg_${it.id}" }) { movie ->
                        QuickDownloadCard(
                            movie = movie,
                            onDownload = { onStartDownload(movie) },
                            onClick = { onMovieClick(movie) }
                        )
                    }
                }
            }
        }
    }

    // Confirm single delete dialog
    pendingDeleteMovie?.let { movie ->
        val sizeBytes = uiState.downloads[movie.id]?.totalBytes ?: 0L
        AlertDialog(
            onDismissRequest = { pendingDeleteMovie = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Remove Download?", color = Color.White) },
            text = {
                Text(
                    text = "Delete \"${movie.title}\" from device storage? This will free ${formatBytes(sizeBytes)}.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDownload(movie)
                        pendingDeleteMovie = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.testTag("confirm_delete_download")
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteMovie = null }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    // Confirm clear all dialog
    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Clear All Downloads?", color = Color.White) },
            text = {
                Text(
                    text = "Remove all downloaded and queued movies from this device? This frees ${formatBytes(uiState.storageStats.downloadsUsedBytes)}.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllDownloads()
                        showClearAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson)
                ) {
                    Text("Clear All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun StorageMeterCard(
    stats: StorageStats,
    modifier: Modifier = Modifier
) {
    val total = stats.deviceTotalBytes.coerceAtLeast(1L).toFloat()
    val appFraction = (stats.downloadsUsedBytes.toFloat() / total).coerceIn(0f, 1f)
    val otherFraction = (stats.otherUsedBytes.toFloat() / total).coerceIn(0f, 1f - appFraction)
    // Ensure a tiny visible sliver when downloads > 0 even on large disks
    val visualAppFraction = if (stats.downloadsUsedBytes > 0L) appFraction.coerceAtLeast(0.03f) else 0f

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storage,
                    contentDescription = null,
                    tint = CinemaCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Device Storage",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${formatBytes(stats.deviceFreeBytes)} free",
                    style = MaterialTheme.typography.labelLarge,
                    color = TravelEmerald
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Segmented bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(HighestSurface)
            ) {
                if (visualAppFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(visualAppFraction)
                            .fillMaxHeight()
                            .background(CinemaCrimson)
                    )
                }
                if (otherFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(otherFraction.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(Color(0xFF52525B))
                    )
                }
                val freeWeight = (1f - visualAppFraction - otherFraction).coerceAtLeast(0.05f)
                Box(
                    modifier = Modifier
                        .weight(freeWeight)
                        .fillMaxHeight()
                        .background(HighestSurface)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StorageLegendDot(
                    color = CinemaCrimson,
                    label = "CineRoam • ${formatBytes(stats.downloadsUsedBytes)}"
                )
                StorageLegendDot(
                    color = Color(0xFF52525B),
                    label = "Other Apps"
                )
                StorageLegendDot(
                    color = HighestSurface,
                    label = "Free"
                )
            }
        }
    }
}

@Composable
private fun StorageLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TravelSettingsCard(
    wifiOnly: Boolean,
    quality: DownloadQuality,
    onWifiOnlyChange: (Boolean) -> Unit,
    onQualityChange: (DownloadQuality) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = if (wifiOnly) TravelEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Wi-Fi Only Downloads",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Protect mobile data while traveling",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = wifiOnly,
                    onCheckedChange = onWifiOnlyChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = TravelEmerald
                    ),
                    modifier = Modifier.testTag("wifi_only_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Download Quality",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DownloadQuality.entries.forEach { option ->
                    FilterChip(
                        selected = quality == option,
                        onClick = { onQualityChange(option) },
                        label = {
                            Text(
                                text = "${option.label} ${option.resolution}",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaCrimson,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveDownloadRow(
    movie: Movie,
    info: DownloadInfo,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("active_download_${movie.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MoviePosterImage(
                movie = movie,
                modifier = Modifier
                    .width(56.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                val pct = (info.progress * 100).toInt()
                val statusText = when (info.status) {
                    DownloadStatus.DOWNLOADING -> {
                        val speed = if (info.speedBytesPerSec > 0L) " • ${formatBytes(info.speedBytesPerSec)}/s" else ""
                        "$pct% • ${formatBytes(info.bytesDownloaded)} / ${formatBytes(info.totalBytes)}$speed"
                    }
                    DownloadStatus.PAUSED -> "Paused • $pct% (${formatBytes(info.bytesDownloaded)})"
                    DownloadStatus.FAILED -> info.errorMessage ?: "Download failed • Tap retry"
                    else -> "Queued…"
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (info.status == DownloadStatus.FAILED) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (info.status == DownloadStatus.FAILED) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { info.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (info.status == DownloadStatus.PAUSED) Color.White else CinemaCrimson,
                    trackColor = HighestSurface
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            when (info.status) {
                DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                    IconButton(onClick = onPause) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = "Pause download",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                DownloadStatus.FAILED -> {
                    IconButton(onClick = onResume) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Retry download",
                            tint = CinemaCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                else -> {
                    IconButton(onClick = onResume) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Resume download",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cancel download",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CompletedDownloadRow(
    movie: Movie,
    info: DownloadInfo,
    onPlayOffline: () -> Unit,
    onCast: () -> Unit,
    onDeleteRequest: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
            .testTag("completed_download_${movie.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    MoviePosterImage(
                        movie = movie,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onPlayOffline,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ObsidianAbyss.copy(alpha = 0.78f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${movie.title} offline",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${movie.durationFormatted} • ${info.quality.resolution} • ${formatBytes(info.totalBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OfflinePin,
                            contentDescription = null,
                            tint = TravelEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Saved on device • Ready offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = TravelEmerald
                        )
                    }
                }
                IconButton(
                    onClick = onDeleteRequest,
                    modifier = Modifier.testTag("delete_download_${movie.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete ${movie.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPlayOffline,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("play_offline_${movie.id}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ObsidianAbyss,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Play Offline",
                        color = ObsidianAbyss,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onCast,
                    modifier = Modifier.height(42.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cast,
                        contentDescription = "Cast to TV",
                        tint = CastCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cast",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDownloadCard(
    movie: Movie,
    onDownload: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            MoviePosterImage(
                movie = movie,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${movie.durationFormatted} • ~${movie.estimatedSizeMb} MB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onDownload,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HighestSurface),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .testTag("quick_download_${movie.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Save",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
