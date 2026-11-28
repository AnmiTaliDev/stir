package dev.anmitali.stir.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.data.settings.DndBehavior
import dev.anmitali.stir.ui.alarmedit.PersistentConfigSheet
import dev.anmitali.stir.ui.common.SettingRow
import dev.anmitali.stir.ui.common.SoundPickerRow
import dev.anmitali.stir.ui.common.stirViewModel
import dev.anmitali.stir.ui.theme.AppThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, onOpenAbout: () -> Unit) {
    val viewModel = stirViewModel { app -> SettingsViewModel(app.settingsRepository) }
    val settings by viewModel.settings.collectAsState()
    var showPersistentDefaultsSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_settings), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SectionHeader(stringResource(R.string.settings_appearance))
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleMedium)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index, AppThemeMode.entries.size),
                            ) {
                                Text(mode.label())
                            }
                        }
                    }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                item {
                    SettingRow(
                        title = stringResource(R.string.settings_dynamic_color),
                        subtitle = stringResource(R.string.settings_dynamic_color_subtitle),
                    ) {
                        Switch(checked = settings.dynamicColorEnabled, onCheckedChange = viewModel::setDynamicColorEnabled)
                    }
                }
            }

            item { DividerItem() }

            item {
                SectionHeader(stringResource(R.string.settings_dnd))
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DndChoiceRow(
                        title = stringResource(R.string.settings_dnd_ring),
                        subtitle = stringResource(R.string.settings_dnd_ring_subtitle),
                        selected = settings.dndBehavior == DndBehavior.RING_THROUGH_DND,
                        onSelect = { viewModel.setDndBehavior(DndBehavior.RING_THROUGH_DND) },
                    )
                    DndChoiceRow(
                        title = stringResource(R.string.settings_dnd_respect),
                        subtitle = stringResource(R.string.settings_dnd_respect_subtitle),
                        selected = settings.dndBehavior == DndBehavior.RESPECT_DND_VIBRATE_ONLY,
                        onSelect = { viewModel.setDndBehavior(DndBehavior.RESPECT_DND_VIBRATE_ONLY) },
                    )
                }
            }

            item { DividerItem() }

            item {
                SectionHeader(stringResource(R.string.settings_defaults))
            }
            item {
                SoundPickerRow(title = stringResource(R.string.settings_default_sound), soundUri = settings.defaultSoundUri, onSoundSelected = viewModel::setDefaultSoundUri)
            }
            item {
                SettingRow(title = stringResource(R.string.settings_default_vibrate)) {
                    Switch(checked = settings.defaultVibrationEnabled, onCheckedChange = viewModel::setDefaultVibrationEnabled)
                }
            }
            item {
                Column {
                    Text(stringResource(R.string.settings_default_volume), style = MaterialTheme.typography.titleMedium)
                    Slider(value = settings.defaultVolume, onValueChange = viewModel::setDefaultVolume)
                }
            }
            item {
                SettingRow(
                    title = stringResource(R.string.settings_default_persistent),
                    subtitle = stringResource(R.string.settings_default_persistent_subtitle),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (settings.defaultPersistent.enabled) {
                            TextButton(onClick = { showPersistentDefaultsSheet = true }) { Text(stringResource(R.string.action_configure)) }
                        }
                        Switch(
                            checked = settings.defaultPersistent.enabled,
                            onCheckedChange = { viewModel.setDefaultPersistent(settings.defaultPersistent.copy(enabled = it)) },
                        )
                    }
                }
            }
            item {
                RingTimeoutRow(seconds = settings.ringTimeoutSeconds, onChange = viewModel::setRingTimeoutSeconds)
            }

            item { DividerItem() }

            item {
                SettingRow(
                    title = stringResource(R.string.about_title),
                    subtitle = stringResource(R.string.settings_about_subtitle),
                ) {
                    TextButton(onClick = onOpenAbout) { Text(stringResource(R.string.action_open)) }
                }
            }
        }
    }

    if (showPersistentDefaultsSheet) {
        PersistentConfigSheet(
            config = settings.defaultPersistent,
            onDismiss = { showPersistentDefaultsSheet = false },
            onChange = viewModel::setDefaultPersistent,
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun DividerItem() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
}

@Composable
private fun DndChoiceRow(title: String, subtitle: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RingTimeoutRow(seconds: Int, onChange: (Int) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.settings_ring_timeout), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.settings_ring_timeout_value, seconds / 60, seconds % 60), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            stringResource(R.string.settings_ring_timeout_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = seconds.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 30f..900f,
        )
    }
}

@Composable
private fun AppThemeMode.label(): String = when (this) {
    AppThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    AppThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
    AppThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
}
