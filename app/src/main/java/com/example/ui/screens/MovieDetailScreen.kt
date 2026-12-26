package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MovieCatalog
import com.example.model.DownloadStatus
import com.example.model.Movie
import com.example.model.formatBytes
import com.example.ui.CineRoamUiState
import com.example.ui.components.CastActionButton
import com.example.ui.components.MoviePosterImage
import com.example.ui.components.PosterCard
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.HighestSurface
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.TravelEmerald

@Composable
fun MovieDetailScreen(
    movie: Movie,
    uiState: CineRoamUiState,
    onBack: () -> Unit,
    onPlay: (Movie) -> Unit,
    onStartDownload: (Movie) -> Unit,
    onPauseDownload: (String) -> Unit,
    onDeleteDownload: (Movie) -> Unit,
    onToggleWatchlist: (Movie) -> Unit,
    onCastMovie: (Movie) -> Unit,
    onOpenCast: () -> Unit,
    onSelectRelated: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val downloadInfo = uiState.downloads[movie.id]
    val progressInfo = uiState.progressMap[movie.id]
    val inWatchlist = movie.id in uiState.watchlistIds
    val related = MovieCatalog.relatedMovies(movie)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Cinematic header artwork
            item(key = "backdrop") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    MoviePosterImage(
                        movie = movie,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to ObsidianAbyss.copy(alpha = 0.65f),
                                        0.45f to Color.Transparent,
                                        1.0f to ObsidianAbyss
                                    )
                                )
                            )
                    )
                    // Floating center play button
                    IconButton(
                        onClick = { onPlay(movie) },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("detail_hero_play")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ObsidianAbyss.copy(alpha = 0.72f))
                                .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${movie.title}",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }
            }

            // Title, metadata pills & primary buttons
            item(key = "metadata") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = CinemaCrimson, shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = "FREE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${movie.matchScore}% Match",
                            style = MaterialTheme.typography.labelMedium,
                            color = TravelEmerald
                        )
                        Text(
                            text = "${movie.year} • ${movie.rating} • ${movie.durationFormatted}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = HighestSurface,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = movie.qualityLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = movie.tagline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary Play Button
                    Button(
                        onClick = { onPlay(movie) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("detail_play_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = ObsidianAbyss
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                downloadInfo?.isAvailableOffline == true -> "Play Offline"
                                progressInfo != null && progressInfo.progressFraction in 0.02f..0.95f ->
                                    "Resume (${progressInfo.remainingMinutes}m left)"
                                else -> "Play Movie"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Secondary Download Button (live progress / pause / delete when done!)
                    val dlStatus = downloadInfo?.status ?: DownloadStatus.NOT_DOWNLOADED
                    Button(
                        onClick = {
                            when (dlStatus) {
                                DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> onPauseDownload(movie.id)
                                DownloadStatus.COMPLETED -> onDeleteDownload(movie)
                                else -> onStartDownload(movie)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("detail_download_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (dlStatus) {
                                DownloadStatus.COMPLETED -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = Color.White
                        )
                    ) {
                        val icon = when (dlStatus) {
                            DownloadStatus.COMPLETED -> Icons.Rounded.CheckCircle
                            DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> Icons.Rounded.Pause
                            DownloadStatus.FAILED -> Icons.Rounded.Refresh
                            else -> Icons.Outlined.Download
                        }
                        val tint = if (dlStatus == DownloadStatus.COMPLETED) TravelEmerald else Color.White
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val label = when (dlStatus) {
                            DownloadStatus.COMPLETED ->
                                "Downloaded (${formatBytes(downloadInfo?.totalBytes ?: 0L)}) • Tap to Remove"
                            DownloadStatus.DOWNLOADING ->
                                "Downloading ${(downloadInfo?.progress?.times(100) ?: 0f).toInt()}% • Tap to Pause"
                            DownloadStatus.PAUSED ->
                                "Resume Download (${(downloadInfo?.progress?.times(100) ?: 0f).toInt()}%)"
                            DownloadStatus.FAILED -> "Retry Download (~${movie.estimatedSizeMb} MB)"
                            else -> "Download for Offline (~${movie.estimatedSizeMb} MB)"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = tint,
                            maxLines = 1
                        )
                    }

                    if (dlStatus == DownloadStatus.DOWNLOADING || dlStatus == DownloadStatus.PAUSED) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { downloadInfo?.progress ?: 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CinemaCrimson,
                            trackColor = HighestSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Action icon strip: My List, Cast, Share, Delete (if saved)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        DetailActionIcon(
                            icon = if (inWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                            label = if (inWatchlist) "Saved" else "My List",
                            tint = if (inWatchlist) TravelEmerald else Color.White,
                            onClick = { onToggleWatchlist(movie) },
                            testTag = "detail_mylist_button"
                        )
                        DetailActionIcon(
                            icon = Icons.Outlined.Cast,
                            label = if (uiState.castState.isConnected) "Casting" else "Cast",
                            tint = if (uiState.castState.isConnected) CastCyan else Color.White,
                            onClick = {
                                if (uiState.castState.isConnected) {
                                    onCastMovie(movie)
                                } else {
                                    onOpenCast()
                                }
                            },
                            testTag = "detail_cast_button"
                        )
                        DetailActionIcon(
                            icon = Icons.Rounded.Share,
                            label = "Share",
                            tint = Color.White,
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Watch \"${movie.title}\" free on CineRoam!"
                                    )
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share movie"))
                            },
                            testTag = "detail_share_button"
                        )
                        if (dlStatus == DownloadStatus.COMPLETED) {
                            DetailActionIcon(
                                icon = Icons.Outlined.Delete,
                                label = "Delete",
                                tint = CinemaCrimson,
                                onClick = { onDeleteDownload(movie) },
                                testTag = "detail_delete_button"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Synopsis & Crew
                    Text(
                        text = movie.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Director: ${movie.director}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cast: ${movie.castMembers}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Audio: ${movie.audioInfo}  •  Subtitles: ${movie.subtitleInfo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // More Like This
            item(key = "more_like_this") {
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "More Like This",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(related, key = { it.id }) { item ->
                        PosterCard(
                            movie = item,
                            onClick = { onSelectRelated(item) },
                            downloadInfo = uiState.downloads[item.id],
                            progressInfo = uiState.progressMap[item.id],
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }
            }
        }

        // Top floating Back & Cast buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ObsidianAbyss.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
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

@Composable
private fun DetailActionIcon(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
