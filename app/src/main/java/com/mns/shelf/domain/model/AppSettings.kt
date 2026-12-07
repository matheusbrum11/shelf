package com.mns.shelf.domain.model

enum class ThemePalette { INDIGO, MONO, PASTEL }

enum class DarkMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val palette: ThemePalette = ThemePalette.INDIGO,
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val simulateOffline: Boolean = false,
)
