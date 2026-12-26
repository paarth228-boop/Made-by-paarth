package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.PauseCircle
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.DownloadInfo
import com.example.model.DownloadStatus
import com.example.model.Movie
import com.example.model.PlaybackProgressInfo
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.TravelEmerald

@Composable
fun MoviePosterImage(
    movie: Movie,
    modifier: Modifier = Modifier,
    contentDescription: String? = movie.title,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackPainter = painterResource(id = movie.fallbackPosterRes)
    val previewPainter = if (LocalInspectionMode.current) fallbackPainter else null

    AsyncImage(
        model = movie.posterUrl ?: movie.fallbackPosterRes,
        contentDescription = contentDescription,
        placeholder = previewPainter ?: fallbackPainter,
        error = fallbackPainter,
        fallback = fallbackPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun CineRoamWordmark(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        listOf(CinemaCrimson, Color(0xFFFF3B30))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "C",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "CineRoam",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        )
    }
}

@Composable
fun CastActionButton(
    isConnected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("cast_button")
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (isConnected) Icons.Outlined.CastConnected else Icons.Outlined.Cast,
                contentDescription = if (isConnected) "Connected to Cast device" else "Cast to TV",
                tint = if (isConnected) CastCyan else tint,
                modifier = Modifier.size(24.dp)
            )
            if (isConnected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CastCyan)
                )
            }
        }
    }
}

@Composable
fun OfflineModeBanner(
    downloadedCount: Int,
    onViewDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDownloads)
            .testTag("offline_mode_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = TravelEmerald,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Offline Mode",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Text(
                    text = if (downloadedCount > 0) {
                        "$downloadedCount saved ${if (downloadedCount == 1) "movie" else "movies"} ready to watch"
                    } else {
                        "No saved movies yet — reconnect to download"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "View",
                style = MaterialTheme.typography.labelLarge,
                color = TravelEmerald
            )
        }
    }
}

@Composable
fun PosterCard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    downloadInfo: DownloadInfo? = null,
    progressInfo: PlaybackProgressInfo? = null,
    showSizeBadge: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("movie_card_${movie.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            MoviePosterImage(
                movie = movie,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom vignette for badge legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianAbyss.copy(alpha = 0.88f))
                        )
                    )
            )

            // Top-left FREE / runtime pill
            if (showSizeBadge) {
                Surface(
                    color = ObsidianAbyss.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "${movie.durationFormatted} • ${movie.estimatedSizeMb}MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }

            // Top-right download state indicator
            when (downloadInfo?.status) {
                DownloadStatus.COMPLETED -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Downloaded offline",
                        tint = TravelEmerald,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                            .background(ObsidianAbyss.copy(alpha = 0.7f), CircleShape)
                    )
                }
                DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                    Icon(
                        imageVector = Icons.Rounded.Downloading,
                        contentDescription = "Downloading",
                        tint = CinemaCrimson,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                            .background(ObsidianAbyss.copy(alpha = 0.7f), CircleShape)
                    )
                }
                DownloadStatus.PAUSED -> {
                    Icon(
                        imageVector = Icons.Rounded.PauseCircle,
                        contentDescription = "Download paused",
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                            .background(ObsidianAbyss.copy(alpha = 0.7f), CircleShape)
                    )
                }
                else -> Unit
            }

            // Bottom progress bar for continue watching or active download
            val activeProgress = when {
                downloadInfo?.status == DownloadStatus.DOWNLOADING -> downloadInfo.progress
                progressInfo != null && progressInfo.progressFraction > 0.02f -> progressInfo.progressFraction
                else -> null
            }
            if (activeProgress != null) {
                LinearProgressIndicator(
                    progress = { activeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter),
                    color = CinemaCrimson,
                    trackColor = Color.White.copy(alpha = 0.28f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = when {
                progressInfo != null && progressInfo.progressFraction in 0.02f..0.95f ->
                    "${progressInfo.remainingMinutes}m left"
                else -> "${movie.durationFormatted} • ${movie.primaryCategory.label}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = CinemaCrimson,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}
