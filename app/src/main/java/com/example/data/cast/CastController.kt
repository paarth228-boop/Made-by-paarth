package com.example.data.cast

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.mediarouter.media.MediaControlIntent
import androidx.mediarouter.media.MediaRouteSelector
import androidx.mediarouter.media.MediaRouter
import com.example.model.Movie
import com.google.android.gms.cast.framework.CastContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CastDeviceRoute(
    val id: String,
    val name: String,
    val description: String?,
    val isSelected: Boolean
)

data class CastUiState(
    val isCastFrameworkAvailable: Boolean = false,
    val isConnected: Boolean = false,
    val connectedDeviceName: String? = null,
    val castingMovieTitle: String? = null,
    val castingMovieId: String? = null,
    val isRemotePlaying: Boolean = false,
    val discoveredDevices: List<CastDeviceRoute> = emptyList(),
    val statusMessage: String? = null
)

@OptIn(UnstableApi::class)
class CastController(private val context: Context) {

    private val _state = MutableStateFlow(CastUiState())
    val state: StateFlow<CastUiState> = _state.asStateFlow()

    private var castContext: CastContext? = null
    private var castPlayer: CastPlayer? = null
    private var mediaRouter: MediaRouter? = null
    private var routeSelector: MediaRouteSelector? = null

    private val routerCallback = object : MediaRouter.Callback() {
        override fun onRouteAdded(router: MediaRouter, route: MediaRouter.RouteInfo) {
            refreshRoutes()
        }

        override fun onRouteRemoved(router: MediaRouter, route: MediaRouter.RouteInfo) {
            refreshRoutes()
        }

        override fun onRouteChanged(router: MediaRouter, route: MediaRouter.RouteInfo) {
            refreshRoutes()
        }

        override fun onRouteSelected(router: MediaRouter, route: MediaRouter.RouteInfo, reason: Int) {
            val isRemote = !route.isDefault && route.supportsControlCategory(MediaControlIntent.CATEGORY_REMOTE_PLAYBACK)
            _state.update {
                it.copy(
                    isConnected = isRemote,
                    connectedDeviceName = if (isRemote) route.name else null,
                    statusMessage = if (isRemote) "Connected to ${route.name}" else null
                )
            }
            refreshRoutes()
        }

        override fun onRouteUnselected(router: MediaRouter, route: MediaRouter.RouteInfo, reason: Int) {
            refreshRoutes()
        }
    }

    init {
        initializeSafely()
    }

    private fun initializeSafely() {
        try {
            mediaRouter = MediaRouter.getInstance(context.applicationContext)
            routeSelector = MediaRouteSelector.Builder()
                .addControlCategory(MediaControlIntent.CATEGORY_REMOTE_PLAYBACK)
                .build()

            routeSelector?.let { selector ->
                mediaRouter?.addCallback(
                    selector,
                    routerCallback,
                    MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY
                )
            }
        } catch (_: Exception) {
            // MediaRouter unavailable in restricted environments
        }

        try {
            val ctx = CastContext.getSharedInstance(context.applicationContext)
            castContext = ctx
            val player = CastPlayer(ctx)
            castPlayer = player
            player.setSessionAvailabilityListener(object : SessionAvailabilityListener {
                override fun onCastSessionAvailable() {
                    val deviceName = ctx.sessionManager.currentCastSession?.castDevice?.friendlyName
                        ?: "Cast Device"
                    _state.update {
                        it.copy(
                            isCastFrameworkAvailable = true,
                            isConnected = true,
                            connectedDeviceName = deviceName,
                            statusMessage = "Connected to $deviceName"
                        )
                    }
                }

                override fun onCastSessionUnavailable() {
                    _state.update {
                        it.copy(
                            isConnected = false,
                            connectedDeviceName = null,
                            castingMovieTitle = null,
                            castingMovieId = null,
                            isRemotePlaying = false,
                            statusMessage = null
                        )
                    }
                }
            })
            player.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _state.update { it.copy(isRemotePlaying = isPlaying) }
                }
            })
            _state.update { it.copy(isCastFrameworkAvailable = true) }
        } catch (_: Exception) {
            // Google Play Services Cast unavailable on this device/emulator; gracefully degrade
            _state.update { it.copy(isCastFrameworkAvailable = false) }
        }
        refreshRoutes()
    }

    fun refreshRoutes() {
        val router = mediaRouter ?: return
        val selector = routeSelector ?: return
        val routes = router.routes
            .filter { route ->
                !route.isDefault &&
                    route.isEnabled &&
                    route.matchesSelector(selector)
            }
            .map { route ->
                CastDeviceRoute(
                    id = route.id,
                    name = route.name,
                    description = route.description,
                    isSelected = route.isSelected
                )
            }
        _state.update { it.copy(discoveredDevices = routes) }
    }

    fun connectToRoute(routeId: String) {
        val router = mediaRouter ?: return
        val target = router.routes.firstOrNull { it.id == routeId } ?: return
        router.selectRoute(target)
    }

    fun castMovie(movie: Movie, startPositionMs: Long = 0L) {
        val player = castPlayer
        if (player == null || !player.isCastSessionAvailable) {
            _state.update {
                it.copy(statusMessage = "Select a Cast-enabled TV on your Wi-Fi network first.")
            }
            return
        }

        val mediaItem = MediaItem.Builder()
            .setMediaId(movie.id)
            .setUri(movie.videoUrl)
            .setMimeType(MimeTypes.VIDEO_MP4)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(movie.title)
                    .setSubtitle(movie.tagline)
                    .build()
            )
            .build()

        player.setMediaItem(mediaItem, startPositionMs)
        player.prepare()
        player.play()

        _state.update {
            it.copy(
                castingMovieId = movie.id,
                castingMovieTitle = movie.title,
                isRemotePlaying = true,
                statusMessage = "Casting ${movie.title}"
            )
        }
    }

    fun toggleRemotePlayPause() {
        val player = castPlayer ?: return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun disconnect() {
        try {
            castContext?.sessionManager?.endCurrentSession(true)
            mediaRouter?.unselect(MediaRouter.UNSELECT_REASON_DISCONNECTED)
        } catch (_: Exception) {
            // Safe ignore
        }
        _state.update {
            it.copy(
                isConnected = false,
                connectedDeviceName = null,
                castingMovieId = null,
                castingMovieTitle = null,
                isRemotePlaying = false,
                statusMessage = null
            )
        }
    }

    fun openSystemCastSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_CAST_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun release() {
        try {
            mediaRouter?.removeCallback(routerCallback)
            castPlayer?.release()
        } catch (_: Exception) {
            // Safe ignore
        }
    }
}
