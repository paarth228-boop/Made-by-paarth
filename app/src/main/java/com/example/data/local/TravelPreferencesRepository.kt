package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DownloadQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.travelDataStore by preferencesDataStore(name = "travel_preferences")

data class TravelPreferences(
    val wifiOnlyDownloads: Boolean = true,
    val downloadQuality: DownloadQuality = DownloadQuality.STANDARD,
    val autoPlayNext: Boolean = true
)

class TravelPreferencesRepository(private val context: Context) {
    private object Keys {
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val QUALITY = stringPreferencesKey("download_quality")
        val AUTO_PLAY = booleanPreferencesKey("auto_play_next")
    }

    val preferencesFlow: Flow<TravelPreferences> = context.travelDataStore.data.map { prefs ->
        val qualityId = prefs[Keys.QUALITY] ?: DownloadQuality.STANDARD.id
        TravelPreferences(
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: true,
            downloadQuality = DownloadQuality.entries.firstOrNull { it.id == qualityId }
                ?: DownloadQuality.STANDARD,
            autoPlayNext = prefs[Keys.AUTO_PLAY] ?: true
        )
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        context.travelDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setDownloadQuality(quality: DownloadQuality) {
        context.travelDataStore.edit { it[Keys.QUALITY] = quality.id }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.travelDataStore.edit { it[Keys.AUTO_PLAY] = enabled }
    }
}
