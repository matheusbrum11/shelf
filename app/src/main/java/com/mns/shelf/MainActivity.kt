package com.mns.shelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mns.shelf.designsystem.theme.ShelfTheme
import com.mns.shelf.ui.MainViewModel
import com.mns.shelf.ui.ShelfApp
import com.mns.shelf.ui.toShelfPalette
import com.mns.shelf.domain.model.DarkMode
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.settings.darkMode) {
                DarkMode.SYSTEM -> isSystemInDarkTheme()
                DarkMode.LIGHT -> false
                DarkMode.DARK -> true
            }
            ShelfTheme(palette = state.settings.palette.toShelfPalette(), darkTheme = darkTheme) {
                ShelfApp(favoritesCount = state.favoritesCount)
            }
        }
    }
}
