package com.mns.shelf.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.mns.designsystem.theme.MnsTheme
import com.mns.designsystem.theme.MnsThemeProvider
import com.mns.designsystem.theme.preset.MnsThemePresets

enum class ShelfPalette(val provider: MnsThemeProvider) {
    INDIGO(MnsThemePresets.IndigoTicket),
    MONO(MnsThemePresets.MonoEvents),
    PASTEL(MnsThemePresets.PastelGlass),
}

@Composable
fun ShelfTheme(
    palette: ShelfPalette = ShelfPalette.INDIGO,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MnsTheme(provider = palette.provider, darkTheme = darkTheme) {
        val colors = MnsTheme.colors
        val base = if (darkTheme) darkColorScheme() else lightColorScheme()
        val scheme = base.copy(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceVariant,
            onSurfaceVariant = colors.onSurfaceVariant,
            outline = colors.outline,
            error = colors.danger,
            onError = colors.onDanger,
        )
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
