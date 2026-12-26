package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.MovieCatalog
import com.example.ui.components.CastDeviceSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.CharcoalStage
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianAbyss
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object DiscoverRoute
@Serializable data object DownloadsRoute
@Serializable data object MyListRoute
@Serializable data class MovieDetailRoute(val movieId: String)
@Serializable data class PlayerRoute(val movieId: String)

private data class TopDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(HomeRoute, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopDestination(DiscoverRoute, "Discover", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    TopDestination(DownloadsRoute, "Downloads", Icons.Rounded.DownloadDone, Icons.Outlined.Download, "nav_downloads"),
    TopDestination(MyListRoute, "My List", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_mylist")
)

@Composable
fun CineRoamRoot(viewModel: CineRoamViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showCastSheet by viewModel.showCastSheet.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val isTopLevel = currentDest?.let { dest ->
        topDestinations.any { dest.hasRoute(it.route::class) }
    } ?: true

    val navigateTop: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val playMovie: (String) -> Unit = { movieId ->
        navController.navigate(PlayerRoute(movieId))
    }

    val openDetail: (String) -> Unit = { movieId ->
        navController.navigate(MovieDetailRoute(movieId))
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianAbyss,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar(
                        containerColor = CharcoalStage,
                        contentColor = Color.White
                    ) {
                        topDestinations.forEach { item ->
                            val selected = currentDest?.hasRoute(item.route::class) == true
                            val showBadge = item.route == DownloadsRoute && uiState.activeDownloadCount > 0
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    if (showBadge) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = CinemaCrimson) {
                                                    Text(uiState.activeDownloadCount.toString(), color = Color.White)
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = Color.White,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver,
                                    indicatorColor = CinemaCrimson.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail(
                        containerColor = CharcoalStage,
                        contentColor = Color.White
                    ) {
                        Spacer(modifier = Modifier.width(8.dp))
                        topDestinations.forEach { item ->
                            val selected = currentDest?.hasRoute(item.route::class) == true
                            val showBadge = item.route == DownloadsRoute && uiState.activeDownloadCount > 0
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    if (showBadge) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = CinemaCrimson) {
                                                    Text(uiState.activeDownloadCount.toString(), color = Color.White)
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = Color.White,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver,
                                    indicatorColor = CinemaCrimson.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                uiState = uiState,
                                onMovieClick = { openDetail(it.id) },
                                onPlayMovie = { playMovie(it.id) },
                                onDownloadMovie = { viewModel.startDownload(it) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                                onOpenCast = { viewModel.openCastSheet() },
                                onOpenDiscover = { navigateTop(DiscoverRoute) },
                                onOpenDownloads = { navigateTop(DownloadsRoute) }
                            )
                        }

                        composable<DiscoverRoute> {
                            DiscoverScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::setSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onToggleDownloadedOnly = viewModel::toggleDownloadedFilter,
                                onToggleShortOnly = viewModel::toggleShortFilter,
                                onClearFilters = viewModel::clearDiscoverFilters,
                                onMovieClick = { openDetail(it.id) },
                                onOpenCast = { viewModel.openCastSheet() }
                            )
                        }

                        composable<DownloadsRoute> {
                            LaunchedEffect(Unit) {
                                viewModel.refreshStorageStats()
                            }
                            DownloadsScreen(
                                uiState = uiState,
                                onPlayMovie = { playMovie(it.id) },
                                onMovieClick = { openDetail(it.id) },
                                onStartDownload = viewModel::startDownload,
                                onPauseDownload = viewModel::pauseDownload,
                                onCancelDownload = viewModel::cancelDownload,
                                onDeleteDownload = viewModel::deleteDownload,
                                onClearAllDownloads = viewModel::clearAllDownloads,
                                onWifiOnlyChange = viewModel::setWifiOnlyDownloads,
                                onQualityChange = viewModel::setDownloadQuality,
                                onCastMovie = { movie ->
                                    if (uiState.castState.isConnected) {
                                        viewModel.castMovie(movie)
                                        viewModel.emitMessage("Casting ${movie.title}")
                                    } else {
                                        viewModel.openCastSheet()
                                    }
                                },
                                onOpenCast = { viewModel.openCastSheet() },
                                onBrowseMovies = { navigateTop(HomeRoute) }
                            )
                        }

                        composable<MyListRoute> {
                            MyListScreen(
                                uiState = uiState,
                                onMovieClick = { openDetail(it.id) },
                                onDownloadAll = viewModel::downloadAllWatchlist,
                                onBrowseMovies = { navigateTop(DiscoverRoute) },
                                onOpenCast = { viewModel.openCastSheet() }
                            )
                        }

                        composable<MovieDetailRoute> { entry ->
                            val args = entry.toRoute<MovieDetailRoute>()
                            val movie = MovieCatalog.findById(args.movieId) ?: MovieCatalog.featuredMovie
                            MovieDetailScreen(
                                movie = movie,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onPlay = { playMovie(it.id) },
                                onStartDownload = viewModel::startDownload,
                                onPauseDownload = viewModel::pauseDownload,
                                onDeleteDownload = viewModel::deleteDownload,
                                onToggleWatchlist = viewModel::toggleWatchlist,
                                onCastMovie = { m ->
                                    val pos = uiState.progressMap[m.id]?.positionMs ?: 0L
                                    viewModel.castMovie(m, pos)
                                    viewModel.emitMessage("Casting ${m.title}")
                                },
                                onOpenCast = { viewModel.openCastSheet() },
                                onSelectRelated = { related ->
                                    navController.navigate(MovieDetailRoute(related.id))
                                }
                            )
                        }

                        composable<PlayerRoute> { entry ->
                            val args = entry.toRoute<PlayerRoute>()
                            val movie = MovieCatalog.findById(args.movieId) ?: MovieCatalog.featuredMovie
                            val localFile = remember(movie.id, uiState.downloads[movie.id]) {
                                viewModel.getLocalFileIfReady(movie.id)
                            }
                            val startPos = uiState.progressMap[movie.id]
                                ?.takeIf { it.progressFraction in 0.02f..0.95f }
                                ?.positionMs ?: 0L

                            VideoPlayerScreen(
                                movie = movie,
                                localFile = localFile,
                                initialPositionMs = startPos,
                                isOnline = uiState.networkState.isConnected,
                                isCastConnected = uiState.castState.isConnected,
                                onSaveProgress = { pos, dur ->
                                    viewModel.savePlaybackProgress(movie.id, pos, dur)
                                },
                                onDownloadClick = { viewModel.startDownload(movie) },
                                onCastClick = { viewModel.openCastSheet() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCastSheet) {
        CastDeviceSheet(
            castState = uiState.castState,
            onDismiss = viewModel::closeCastSheet,
            onConnectRoute = viewModel::connectToCastRoute,
            onToggleRemotePlayPause = viewModel::toggleRemotePlayPause,
            onDisconnect = viewModel::disconnectCast,
            onOpenSystemCast = viewModel::openSystemCastSettings
        )
    }
}
