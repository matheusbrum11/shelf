package com.mns.shelf.domain.repository

import com.mns.shelf.domain.model.AppSettings
import com.mns.shelf.domain.model.DarkMode
import com.mns.shelf.domain.model.ThemePalette
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setPalette(palette: ThemePalette)
    suspend fun setDarkMode(mode: DarkMode)
    suspend fun setSimulateOffline(enabled: Boolean)
}
