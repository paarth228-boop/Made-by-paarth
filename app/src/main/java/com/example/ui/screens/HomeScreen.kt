package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DownloadInfo
import com.example.model.DownloadStatus
import com.example.model.Movie
import com.example.model.MovieCategory
import com.example.model.PlaybackProgressInfo
import com.example.ui.CineRoamUiState
import com.example.ui.components.CastActionButton
import com.example.ui.components.CineRoamWordmark
import com.example.ui.components.MoviePosterImage
import com.example.ui.components.OfflineModeBanner
import com.example.ui.components.PosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.TravelEmerald

@Composable
fun HomeScreen(
    uiState: CineRoamUiState,
    onMovieClick: (Movie) -> Unit,
    onPlayMovie: (Movie) -> Unit,
    onDownloadMovie: (Movie) -> Unit,
    onToggleWatchlist: (Movie) -> Unit,
    onOpenCast: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featured = uiState.featuredMovie
    val featuredDownload = uiState.downloads[featured.id]
    val featuredProgress = uiState.progressMap[featured.id]
    val inWatchlist = featured.id in uiState.watchlistIds

    val travelPicks = uiState.movies.filter { it.isTravelPick }
    val sciFiMystery = uiState.movies.filter {
        MovieCategory.SCI_FI in it.categories || MovieCategory.MYSTERY in it.categories
    }
    val adventureDocs = uiState.movies.filter {
        MovieCategory.DOCUMENTARY in it.categories || MovieCategory.ADVENTURE in it.categories
    }
    val animationAction = uiState.movies.filter {
        MovieCategory.ANIMATION in it.categories || MovieCategory.ACTION in it.categories
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Full-bleed Netflix-inspired Hero Banner
            item(key = "hero") {
                HeroBanner(
                    movie = featured,
                    downloadInfo = featuredDownload,
                    progressInfo = featuredProgress,
                    inWatchlist = inWatchlist,
                    onPlay = { onPlayMovie(featured) },
                    onDownload = {
                        if (featuredDownload?.isAvailableOffline == true) {
                            onOpenDownloads()
                        } else {
                            onDownloadMovie(featured)
                        }
                    },
                    onToggleWatchlist = { onToggleWatchlist(featured) },
                    onInfo = { onMovieClick(featured) }
                )
            }

            // Offline mode banner if disconnected
            if (!uiState.networkState.isConnected) {
                item(key = "offline_banner") {
                    OfflineModeBanner(
                        downloadedCount = uiState.completedDownloads.size,
                        onViewDownloads = onOpenDownloads,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            // Continue Watching rail (only when user has started watching something)
            if (uiState.continueWatching.isNotEmpty()) {
                item(key = "continue_watching") {
                    Spacer(modifier = Modifier.height(20.dp))
                    SectionHeader(
                        title = "Continue Watching",
                        subtitle = "Pick up right where you paused"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.continueWatching, key = { it.first.id }) { (movie, prog) ->
                            PosterCard(
                                movie = movie,
                                onClick = { onPlayMovie(movie) },
                                downloadInfo = uiState.downloads[movie.id],
                                progressInfo = prog,
                                modifier = Modifier.width(126.dp)
                            )
                        }
                    }
                }
            }

            // Saved Offline quick rail if user has downloaded films
            if (uiState.completedDownloads.isNotEmpty()) {
                item(key = "ready_offline") {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(
                        title = "Saved for Offline",
                        subtitle = "Watch anywhere without signal",
                        actionLabel = "Manage",
                        onActionClick = onOpenDownloads
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.completedDownloads, key = { "off_${it.first.id}" }) { (movie, info) ->
                            PosterCard(
                                movie = movie,
                                onClick = { onPlayMovie(movie) },
                                downloadInfo = info,
                                showSizeBadge = false,
                                modifier = Modifier.width(126.dp)
                            )
                        }
                    }
                }
            }

            // Top Travel Picks
            item(key = "travel_picks") {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(
                    title = "Flight & Commute Picks",
                    subtitle = "Fast downloads sized for life on the move",
                    actionLabel = "See All",
                    onActionClick = onOpenDiscover
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(travelPicks, key = { "tr_${it.id}" }) { movie ->
                        PosterCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) },
                            downloadInfo = uiState.downloads[movie.id],
                            progressInfo = uiState.progressMap[movie.id],
                            showSizeBadge = true,
                            modifier = Modifier.width(136.dp)
                        )
                    }
                }
            }

            // Sci-Fi & Mystery
            item(key = "scifi_mystery") {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(title = "Sci-Fi & Mystery")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sciFiMystery, key = { "sf_${it.id}" }) { movie ->
                        PosterCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) },
                            downloadInfo = uiState.downloads[movie.id],
                            progressInfo = uiState.progressMap[movie.id],
                            modifier = Modifier.width(126.dp)
                        )
                    }
                }
            }

            // Travel & Adventure Docs
            item(key = "adventure_docs") {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(title = "Roads & Horizons")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(adventureDocs, key = { "ad_${it.id}" }) { movie ->
                        PosterCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) },
                            downloadInfo = uiState.downloads[movie.id],
                            progressInfo = uiState.progressMap[movie.id],
                            modifier = Modifier.width(126.dp)
                        )
                    }
                }
            }

            // Animation & Action
            item(key = "animation_action") {
                Spacer(modifier = Modifier.height(26.dp))
                SectionHeader(title = "Action & Open Cinema")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(animationAction, key = { "aa_${it.id}" }) { movie ->
                        PosterCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) },
                            downloadInfo = uiState.downloads[movie.id],
                            progressInfo = uiState.progressMap[movie.id],
                            modifier = Modifier.width(126.dp)
                        )
                    }
                }
            }
        }

        // Translucent Top Bar Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianAbyss.copy(alpha = 0.88f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CineRoamWordmark()

            Row(verticalAlignment = Alignment.CenterVertically) {
                CastActionButton(
                    isConnected = uiState.castState.isConnected,
                    onClick = onOpenCast
                )
                IconButton(
                    onClick = onOpenDiscover,
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search movies",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(
    movie: Movie,
    downloadInfo: DownloadInfo?,
    progressInfo: PlaybackProgressInfo?,
    inWatchlist: Boolean,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onInfo: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
            .clickable(onClick = onInfo)
    ) {
        MoviePosterImage(
            movie = movie,
            modifier = Modifier.fillMaxSize()
        )
        // Rich top & bottom cinema scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianAbyss.copy(alpha = 0.55f),
                            0.35f to Color.Transparent,
                            0.65f to ObsidianAbyss.copy(alpha = 0.65f),
                            1.0f to ObsidianAbyss
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CinemaCrimson,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "FREE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (downloadInfo?.isAvailableOffline == true) {
                    Surface(
                        color = TravelEmerald.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.border(1.dp, TravelEmerald.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = "OFFLINE READY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TravelEmerald,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${movie.year} • ${movie.durationFormatted} • ${movie.qualityLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = movie.title,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = movie.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Primary Netflix-style CTA row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("hero_play_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = ObsidianAbyss
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            downloadInfo?.isAvailableOffline == true -> "Play Offline"
                            progressInfo != null && progressInfo.progressFraction in 0.02f..0.95f -> "Resume"
                            else -> "Play"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = onDownload,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_download_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White
                    )
                ) {
                    val dlIcon = when (downloadInfo?.status) {
                        DownloadStatus.COMPLETED -> Icons.Rounded.CheckCircle
                        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> Icons.Rounded.Downloading
                        else -> Icons.Outlined.Download
                    }
                    Icon(
                        imageVector = dlIcon,
                        contentDescription = null,
                        tint = if (downloadInfo?.isAvailableOffline == true) TravelEmerald else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (downloadInfo?.status) {
                            DownloadStatus.COMPLETED -> "Saved"
                            DownloadStatus.DOWNLOADING -> "${(downloadInfo.progress * 100).toInt()}%"
                            DownloadStatus.PAUSED -> "Resume"
                            else -> "Download"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary quiet icons row: My List & Info
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleWatchlist)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("hero_mylist_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (inWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (inWatchlist) "Saved" else "My List",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onInfo)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("hero_info_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
