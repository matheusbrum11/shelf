package com.mns.shelf.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mns.shelf.designsystem.theme.ShelfPalette
import com.mns.shelf.domain.model.AppSettings
import com.mns.shelf.domain.model.ThemePalette
import com.mns.shelf.domain.repository.ProductRepository
import com.mns.shelf.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val favoritesCount: Int = 0,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    productRepository: ProductRepository,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.settings,
        productRepository.observeFavorites(),
    ) { settings, favorites -> MainUiState(settings, favorites.size) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState())
}

fun ThemePalette.toShelfPalette(): ShelfPalette = when (this) {
    ThemePalette.INDIGO -> ShelfPalette.INDIGO
    ThemePalette.MONO -> ShelfPalette.MONO
    ThemePalette.PASTEL -> ShelfPalette.PASTEL
}
