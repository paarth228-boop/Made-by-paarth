package com.example

import android.app.Application
import com.example.data.addons.StremioAddonRepository
import com.example.data.cast.CastController
import com.example.data.download.OfflineDownloadManager
import com.example.data.local.CineRoamDatabase
import com.example.data.local.TravelPreferencesRepository
import com.example.data.network.NetworkMonitor

class AppContainer(application: Application) {
    val database: CineRoamDatabase = CineRoamDatabase.getInstance(application)
    val networkMonitor: NetworkMonitor = NetworkMonitor(application)
    val preferencesRepository: TravelPreferencesRepository = TravelPreferencesRepository(application)
    val downloadManager: OfflineDownloadManager = OfflineDownloadManager(
        context = application,
        downloadDao = database.downloadDao(),
        networkMonitor = networkMonitor
    )
    val addonRepository: StremioAddonRepository = StremioAddonRepository(
        addonDao = database.stremioAddonDao()
    )
    val castController: CastController = CastController(application)
}

class CineRoamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
