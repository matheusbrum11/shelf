package com.mns.shelf.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mns.shelf.domain.model.AppSettings
import com.mns.shelf.domain.model.DarkMode
import com.mns.shelf.domain.model.ThemePalette
import com.mns.shelf.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun onPaletteSelect(palette: ThemePalette) {
        viewModelScope.launch { repository.setPalette(palette) }
    }

    fun onDarkModeSelect(mode: DarkMode) {
        viewModelScope.launch { repository.setDarkMode(mode) }
    }

    fun onSimulateOfflineChange(enabled: Boolean) {
        viewModelScope.launch { repository.setSimulateOffline(enabled) }
    }
}
