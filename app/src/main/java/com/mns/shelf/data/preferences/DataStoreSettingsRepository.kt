package com.mns.shelf.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mns.shelf.domain.model.AppSettings
import com.mns.shelf.domain.model.DarkMode
import com.mns.shelf.domain.model.ThemePalette
import com.mns.shelf.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences ->
            AppSettings(
                palette = preferences[PALETTE].toEnumOr(ThemePalette.INDIGO),
                darkMode = preferences[DARK_MODE].toEnumOr(DarkMode.SYSTEM),
                simulateOffline = preferences[SIMULATE_OFFLINE] ?: false,
            )
        }
        .distinctUntilChanged()

    override suspend fun setPalette(palette: ThemePalette) {
        dataStore.edit { it[PALETTE] = palette.name }
    }

    override suspend fun setDarkMode(mode: DarkMode) {
        dataStore.edit { it[DARK_MODE] = mode.name }
    }

    override suspend fun setSimulateOffline(enabled: Boolean) {
        dataStore.edit { it[SIMULATE_OFFLINE] = enabled }
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOr(default: T): T =
        this?.let { value -> enumValues<T>().firstOrNull { it.name == value } } ?: default

    private companion object {
        val PALETTE = stringPreferencesKey("palette")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val SIMULATE_OFFLINE = booleanPreferencesKey("simulate_offline")
    }
}
