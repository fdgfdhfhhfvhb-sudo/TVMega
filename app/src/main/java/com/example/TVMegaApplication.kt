package com.example

import android.app.Application
import com.example.data.database.TVMegaDatabase
import com.example.data.network.NetworkMonitor
import com.example.data.network.SupabaseClient
import com.example.data.repositories.CatalogRepository
import com.example.data.repositories.UserDataRepository
import com.example.data.settings.PreferencesManager

/**
 * Simple manual dependency container for TVMega using Constructor Injection.
 */
class AppContainer(application: Application) {
    val database: TVMegaDatabase = TVMegaDatabase.getInstance(application)
    val preferencesManager: PreferencesManager = PreferencesManager(application)
    val networkMonitor: NetworkMonitor = NetworkMonitor(application)
    val catalogRepository: CatalogRepository = CatalogRepository(SupabaseClient.api)
    val userDataRepository: UserDataRepository = UserDataRepository(
        watchlistDao = database.watchlistDao(),
        watchHistoryDao = database.watchHistoryDao(),
        favoriteMusicDao = database.favoriteMusicDao(),
        preferencesManager = preferencesManager,
        api = SupabaseClient.api,
    )
}

class TVMegaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
