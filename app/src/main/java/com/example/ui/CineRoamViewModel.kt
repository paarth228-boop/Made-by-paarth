package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.MovieCatalog
import com.example.data.cast.CastUiState
import com.example.data.download.DownloadStartResult
import com.example.data.local.PlaybackProgressEntity
import com.example.data.local.TravelPreferences
import com.example.data.local.WatchlistEntity
import com.example.data.network.NetworkState
import com.example.model.DownloadInfo
import com.example.model.DownloadQuality
import com.example.model.DownloadStatus
import com.example.model.Movie
import com.example.model.MovieCategory
import com.example.model.PlaybackProgressInfo
import com.example.model.StorageStats
import com.example.model.formatBytes
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class CineRoamUiState(
    val movies: List<Movie> = MovieCatalog.movies,
    val featuredMovie: Movie = MovieCatalog.featuredMovie,
    val downloads: Map<String, DownloadInfo> = emptyMap(),
    val watchlistIds: Set<String> = emptySet(),
    val progressMap: Map<String, PlaybackProgressInfo> = emptyMap(),
    val storageStats: StorageStats = StorageStats(),
    val preferences: TravelPreferences = TravelPreferences(),
    val networkState: NetworkState = NetworkState(),
    val castState: CastUiState = CastUiState(),
    val searchQuery: String = "",
    val selectedCategory: MovieCategory = MovieCategory.ALL,
    val filterDownloadedOnly: Boolean = false,
    val filterShortOnly: Boolean = false
) {
    val activeDownloads: List<Pair<Movie, DownloadInfo>>
        get() = downloads.values
            .filter {
                it.status == DownloadStatus.DOWNLOADING ||
                    it.status == DownloadStatus.QUEUED ||
                    it.status == DownloadStatus.PAUSED ||
                    it.status == DownloadStatus.FAILED
            }
            .sortedBy {
                when (it.status) {
                    DownloadStatus.DOWNLOADING -> 0
                    DownloadStatus.QUEUED -> 1
                    DownloadStatus.PAUSED -> 2
                    else -> 3
                }
            }
            .mapNotNull { info -> MovieCatalog.findById(info.movieId)?.let { it to info } }

    val completedDownloads: List<Pair<Movie, DownloadInfo>>
        get() = downloads.values
            .filter { it.isAvailableOffline }
            .sortedByDescending { it.completedAtMs ?: 0L }
            .mapNotNull { info -> MovieCatalog.findById(info.movieId)?.let { it to info } }

    val activeDownloadCount: Int
        get() = downloads.values.count {
            it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED
        }

    val continueWatching: List<Pair<Movie, PlaybackProgressInfo>>
        get() = progressMap.values
            .filter { it.progressFraction in 0.02f..0.95f }
            .sortedByDescending { it.updatedAtMs }
            .mapNotNull { p -> MovieCatalog.findById(p.movieId)?.let { it to p } }

    val watchlistMovies: List<Movie>
        get() = watchlistIds.mapNotNull { MovieCatalog.findById(it) }

    val filteredDiscoverMovies: List<Movie>
        get() {
            val q = searchQuery.trim().lowercase()
            return movies.filter { movie ->
                val matchesQuery = q.isEmpty() ||
                    movie.title.lowercase().contains(q) ||
                    movie.director.lowercase().contains(q) ||
                    movie.synopsis.lowercase().contains(q) ||
                    movie.categories.any { it.label.lowercase().contains(q) }
                val matchesCat = selectedCategory == MovieCategory.ALL || selectedCategory in movie.categories
                val matchesDownloaded = !filterDownloadedOnly || (downloads[movie.id]?.isAvailableOffline == true)
                val matchesShort = !filterShortOnly || movie.durationMinutes <= 12
                matchesQuery && matchesCat && matchesDownloaded && matchesShort
            }
        }
}

class CineRoamViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(MovieCategory.ALL)
    private val _filterDownloadedOnly = MutableStateFlow(false)
    private val _filterShortOnly = MutableStateFlow(false)
    private val _showCastSheet = MutableStateFlow(false)
    val showCastSheet: StateFlow<Boolean> = _showCastSheet.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val filterFlow = combine(
        _searchQuery,
        _selectedCategory,
        _filterDownloadedOnly,
        _filterShortOnly
    ) { q, cat, downloadedOnly, shortOnly ->
        FilterBundle(q, cat, downloadedOnly, shortOnly)
    }

    private val watchlistFlow = container.database.watchlistDao().observeAll()
    private val progressFlow = container.database.playbackProgressDao().observeAll()

    val uiState: StateFlow<CineRoamUiState> = combine(
        combine(
            container.downloadManager.downloadsMap,
            watchlistFlow,
            progressFlow,
            container.downloadManager.storageStats
        ) { downloads, watchlist, progress, storage ->
            DataBundle(
                downloads = downloads,
                watchlistIds = watchlist.map { it.movieId }.toSet(),
                progressMap = progress.associate {
                    it.movieId to PlaybackProgressInfo(
                        movieId = it.movieId,
                        positionMs = it.positionMs,
                        durationMs = it.durationMs,
                        updatedAtMs = it.updatedAtMs
                    )
                },
                storage = storage
            )
        },
        combine(
            container.preferencesRepository.preferencesFlow,
            container.networkMonitor.state,
            container.castController.state,
            filterFlow
        ) { prefs, net, cast, filters ->
            ContextBundle(prefs, net, cast, filters)
        }
    ) { data, ctx ->
        CineRoamUiState(
            downloads = data.downloads,
            watchlistIds = data.watchlistIds,
            progressMap = data.progressMap,
            storageStats = data.storage,
            preferences = ctx.prefs,
            networkState = ctx.net,
            castState = ctx.cast,
            searchQuery = ctx.filters.query,
            selectedCategory = ctx.filters.category,
            filterDownloadedOnly = ctx.filters.downloadedOnly,
            filterShortOnly = ctx.filters.shortOnly
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CineRoamUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: MovieCategory) {
        _selectedCategory.value = category
    }

    fun toggleDownloadedFilter() {
        _filterDownloadedOnly.value = !_filterDownloadedOnly.value
    }

    fun toggleShortFilter() {
        _filterShortOnly.value = !_filterShortOnly.value
    }

    fun clearDiscoverFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = MovieCategory.ALL
        _filterDownloadedOnly.value = false
        _filterShortOnly.value = false
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            val dao = container.database.watchlistDao()
            if (dao.contains(movie.id)) {
                dao.remove(movie.id)
                emitMessage("Removed ${movie.title} from My List")
            } else {
                dao.add(WatchlistEntity(movieId = movie.id))
                emitMessage("Saved ${movie.title} to My List")
            }
        }
    }

    fun startDownload(movie: Movie) {
        val prefs = uiState.value.preferences
        val result = container.downloadManager.startOrResumeDownload(
            movie = movie,
            quality = prefs.downloadQuality,
            wifiOnly = prefs.wifiOnlyDownloads
        )
        when (result) {
            DownloadStartResult.Started -> emitMessage("Downloading ${movie.title} for offline viewing")
            DownloadStartResult.BlockedByWifiOnly -> emitMessage("Wi-Fi only is enabled. Connect to Wi-Fi or turn it off in Downloads.")
            DownloadStartResult.Offline -> emitMessage("No internet connection. Reconnect to start download.")
            DownloadStartResult.AlreadyCompleted -> emitMessage("${movie.title} is already saved offline.")
        }
    }

    fun pauseDownload(movieId: String) {
        container.downloadManager.pauseDownload(movieId)
    }

    fun cancelDownload(movieId: String) {
        container.downloadManager.cancelDownload(movieId)
        emitMessage("Download canceled")
    }

    fun deleteDownload(movie: Movie) {
        viewModelScope.launch {
            val freed = container.downloadManager.deleteDownload(movie.id)
            emitMessage("Deleted ${movie.title} • Freed ${formatBytes(freed)}")
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            val freed = container.downloadManager.clearAllDownloads()
            emitMessage("Cleared all downloads • Freed ${formatBytes(freed)}")
        }
    }

    fun downloadAllWatchlist() {
        val list = uiState.value.watchlistMovies
        val prefs = uiState.value.preferences
        var started = 0
        var blockedWifi = false
        var offline = false
        for (movie in list) {
            val info = uiState.value.downloads[movie.id]
            if (info?.isAvailableOffline == true) continue
            when (container.downloadManager.startOrResumeDownload(movie, prefs.downloadQuality, prefs.wifiOnlyDownloads)) {
                DownloadStartResult.Started -> started++
                DownloadStartResult.BlockedByWifiOnly -> blockedWifi = true
                DownloadStartResult.Offline -> offline = true
                DownloadStartResult.AlreadyCompleted -> Unit
            }
        }
        when {
            started > 0 -> emitMessage("Started $started offline ${if (started == 1) "download" else "downloads"}")
            offline -> emitMessage("You're offline. Reconnect to download your list.")
            blockedWifi -> emitMessage("Wi-Fi only is enabled in Downloads settings.")
            else -> emitMessage("Everything in My List is already downloaded!")
        }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setWifiOnlyDownloads(enabled)
        }
    }

    fun setDownloadQuality(quality: DownloadQuality) {
        viewModelScope.launch {
            container.preferencesRepository.setDownloadQuality(quality)
            emitMessage("Download quality set to ${quality.label} (${quality.resolution})")
        }
    }

    fun savePlaybackProgress(movieId: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        viewModelScope.launch {
            container.database.playbackProgressDao().upsert(
                PlaybackProgressEntity(
                    movieId = movieId,
                    positionMs = positionMs.coerceIn(0L, durationMs),
                    durationMs = durationMs,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun getLocalFileIfReady(movieId: String): File? =
        container.downloadManager.getLocalFileIfReady(movieId)

    fun refreshStorageStats() {
        container.downloadManager.refreshStorageStats()
    }

    fun openCastSheet() {
        container.castController.refreshRoutes()
        _showCastSheet.value = true
    }

    fun closeCastSheet() {
        _showCastSheet.value = false
    }

    fun connectToCastRoute(routeId: String) {
        container.castController.connectToRoute(routeId)
    }

    fun castMovie(movie: Movie, startPositionMs: Long = 0L) {
        container.castController.castMovie(movie, startPositionMs)
    }

    fun toggleRemotePlayPause() {
        container.castController.toggleRemotePlayPause()
    }

    fun disconnectCast() {
        container.castController.disconnect()
    }

    fun openSystemCastSettings() {
        val launched = container.castController.openSystemCastSettings()
        if (!launched) {
            emitMessage("System Cast settings are not available on this device.")
        }
    }

    fun emitMessage(msg: String) {
        _snackbarMessages.tryEmit(msg)
    }

    private data class FilterBundle(
        val query: String,
        val category: MovieCategory,
        val downloadedOnly: Boolean,
        val shortOnly: Boolean
    )

    private data class DataBundle(
        val downloads: Map<String, DownloadInfo>,
        val watchlistIds: Set<String>,
        val progressMap: Map<String, PlaybackProgressInfo>,
        val storage: StorageStats
    )

    private data class ContextBundle(
        val prefs: TravelPreferences,
        val net: NetworkState,
        val cast: CastUiState,
        val filters: FilterBundle
    )

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CineRoamViewModel(container) as T
        }
    }
}
