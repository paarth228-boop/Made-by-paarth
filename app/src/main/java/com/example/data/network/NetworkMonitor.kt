package com.example.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NetworkState(
    val isConnected: Boolean = true,
    val isWifi: Boolean = true
)

class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _state = MutableStateFlow(currentNetworkState())
    val state: StateFlow<NetworkState> = _state.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _state.value = currentNetworkState()
        }

        override fun onLost(network: Network) {
            _state.value = currentNetworkState()
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            _state.value = currentNetworkState()
        }
    }

    init {
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, callback)
        } catch (_: Exception) {
            // Keep initial snapshot if registration fails on restricted devices
        }
    }

    fun currentNetworkState(): NetworkState {
        return try {
            val active = connectivityManager.activeNetwork ?: return NetworkState(false, false)
            val caps = connectivityManager.getNetworkCapabilities(active)
                ?: return NetworkState(false, false)
            val connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            NetworkState(isConnected = connected, isWifi = isWifi)
        } catch (_: Exception) {
            NetworkState(isConnected = true, isWifi = true)
        }
    }
}
