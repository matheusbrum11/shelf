package com.mns.shelf.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mns.designsystem.component.action.MnsButton
import com.mns.designsystem.component.action.MnsButtonVariant
import com.mns.designsystem.component.action.MnsSegment
import com.mns.designsystem.component.action.MnsSegmentedControl
import com.mns.designsystem.component.input.MnsSwitch
import com.mns.designsystem.component.layout.MnsCard
import com.mns.designsystem.component.layout.MnsCardVariant
import com.mns.designsystem.component.layout.MnsScaffold
import com.mns.designsystem.component.layout.MnsTopBar
import com.mns.designsystem.component.text.MnsHeading
import com.mns.designsystem.component.text.MnsHeadingLevel
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.R
import com.mns.shelf.designsystem.motion.rememberStaggerState
import com.mns.shelf.designsystem.motion.staggeredEntrance
import com.mns.shelf.designsystem.text.ShinyText
import com.mns.shelf.domain.model.DarkMode
import com.mns.shelf.domain.model.ThemePalette

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stagger = rememberStaggerState()
    val palettes = ThemePalette.entries
    val modes = DarkMode.entries
    val context = LocalContext.current

    MnsScaffold(
        topBar = { MnsTopBar(title = stringResource(R.string.settings_title)) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = MnsTheme.spacing.screenHorizontal, vertical = MnsTheme.spacing.base),
            verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.base),
        ) {
            SettingsSection(
                title = stringResource(R.string.settings_palette),
                modifier = Modifier.staggeredEntrance(stagger, "palette", 0),
            ) {
                MnsSegmentedControl(
                    segments = palettes.map { MnsSegment(stringResource(it.labelRes())) },
                    selectedIndex = palettes.indexOf(settings.palette),
                    onSelect = { viewModel.onPaletteSelect(palettes[it]) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SettingsSection(
                title = stringResource(R.string.settings_appearance),
                modifier = Modifier.staggeredEntrance(stagger, "appearance", 1),
            ) {
                MnsSegmentedControl(
                    segments = modes.map { MnsSegment(stringResource(it.labelRes())) },
                    selectedIndex = modes.indexOf(settings.darkMode),
                    onSelect = { viewModel.onDarkModeSelect(modes[it]) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                SettingsSection(
                    title = stringResource(R.string.settings_language),
                    modifier = Modifier.staggeredEntrance(stagger, "language", 2),
                ) {
                    MnsText(
                        text = stringResource(R.string.settings_language_description),
                        style = MnsTheme.typography.bodySmall,
                        color = MnsTheme.colors.textSecondary,
                    )
                    MnsButton(
                        text = stringResource(R.string.settings_language_open),
                        onClick = { context.openAppLanguageSettings() },
                        variant = MnsButtonVariant.OUTLINED,
                        fillMaxWidth = true,
                    )
                }
            }
            SettingsSection(
                title = stringResource(R.string.settings_developer),
                modifier = Modifier.staggeredEntrance(stagger, "developer", 3),
            ) {
                MnsSwitch(
                    checked = settings.simulateOffline,
                    onCheckedChange = viewModel::onSimulateOfflineChange,
                    label = stringResource(R.string.settings_simulate_offline),
                    description = stringResource(R.string.settings_simulate_offline_description),
                )
            }
            MnsCard(
                variant = MnsCardVariant.ACCENT,
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(stagger, "stack", 4),
            ) {
                MnsHeading(text = stringResource(R.string.settings_stack), level = MnsHeadingLevel.H4)
                ShinyText(text = stringResource(R.string.settings_stack_description))
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
    ) {
        MnsText(
            text = title,
            style = MnsTheme.typography.titleSmall,
            color = MnsTheme.colors.textSecondary,
        )
        content()
    }
}

private fun ThemePalette.labelRes(): Int = when (this) {
    ThemePalette.INDIGO -> R.string.settings_palette_indigo
    ThemePalette.MONO -> R.string.settings_palette_mono
    ThemePalette.PASTEL -> R.string.settings_palette_pastel
}

private fun DarkMode.labelRes(): Int = when (this) {
    DarkMode.SYSTEM -> R.string.settings_mode_system
    DarkMode.LIGHT -> R.string.settings_mode_light
    DarkMode.DARK -> R.string.settings_mode_dark
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Context.openAppLanguageSettings() {
    val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", packageName, null))
    runCatching { startActivity(intent) }
}
