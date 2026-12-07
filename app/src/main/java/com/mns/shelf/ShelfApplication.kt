package com.mns.shelf

import android.app.Application
import com.mns.shelf.core.observability.Logger
import com.mns.shelf.core.observability.ObservabilityInitializer
import com.mns.shelf.core.observability.info
import com.mns.shelf.data.remote.NetworkSimulator
import com.mns.shelf.di.ApplicationScope
import com.mns.shelf.domain.repository.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltAndroidApp
class ShelfApplication : Application() {

    @Inject lateinit var settingsRepository: SettingsRepository

    @Inject lateinit var networkSimulator: NetworkSimulator

    @Inject lateinit var observabilityInitializer: ObservabilityInitializer

    @Inject lateinit var logger: Logger

    @Inject @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        observabilityInitializer.initialize(this)
        logger.info("App", "Shelf ${BuildConfig.VERSION_NAME} started")
        settingsRepository.settings
            .map { it.simulateOffline }
            .distinctUntilChanged()
            .onEach { offline ->
                networkSimulator.isOffline = offline
                logger.event("network_simulation_changed", mapOf("offline" to offline))
            }
            .launchIn(applicationScope)
    }
}
