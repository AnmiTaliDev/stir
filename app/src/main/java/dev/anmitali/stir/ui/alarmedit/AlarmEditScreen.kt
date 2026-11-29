package dev.anmitali.stir.ui.alarmedit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.Alarm
import dev.anmitali.stir.domain.model.AlarmGroup
import dev.anmitali.stir.domain.model.RepeatDays
import dev.anmitali.stir.domain.model.SnoozeConfig
import dev.anmitali.stir.ui.common.SettingRow
import dev.anmitali.stir.ui.common.SoundPickerRow
import dev.anmitali.stir.ui.common.WEEKDAYS
import dev.anmitali.stir.ui.common.WEEKENDS
import dev.anmitali.stir.ui.common.stirViewModel
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditScreen(
    alarmId: Long,
    onDone: () -> Unit,
) {
    val viewModel = stirViewModel { app ->
        AlarmEditViewModel(alarmId, app.alarmRepository, app.alarmGroupRepository, app.settingsRepository, app.schedulingCoordinator)
    }
    val uiState by viewModel.uiState.collectAsState()
    val alarm = uiState.alarm

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (uiState.isNew) R.string.alarm_edit_title_new else R.string.alarm_edit_title_edit), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (!uiState.isNew) {
                        FilledTonalIconButton(onClick = { viewModel.delete() }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.alarm_edit_delete))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Button(
                        onClick = { viewModel.save() },
                        enabled = alarm != null,
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                },
            )
        },
    ) { padding ->
        if (alarm == null) return@Scaffold

        var showPersistentSheet by rememberSaveable { mutableStateOf(false) }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                StirTimePicker(
                    hour = alarm.hour,
                    minute = alarm.minute,
                    onTimeChange = viewModel::setTime,
                )
            }

            item {
                RepeatDaysSection(
                    alarm = alarm,
                    onToggleDay = viewModel::toggleDay,
                    onSetRepeatDays = viewModel::setRepeatDays,
                )
            }

            item {
                OutlinedTextField(
                    value = alarm.label,
                    onValueChange = viewModel::setLabel,
                    label = { Text(stringResource(R.string.alarm_edit_label)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                SoundPickerRow(title = stringResource(R.string.alarm_edit_sound), soundUri = alarm.soundUri, onSoundSelected = viewModel::setSoundUri)
            }

            item {
                SettingRow(title = stringResource(R.string.alarm_edit_vibrate)) {
                    Switch(checked = alarm.vibrationEnabled, onCheckedChange = viewModel::setVibrationEnabled)
                }
            }

            item {
                VolumeRow(alarm.volume, onVolumeChange = viewModel::setVolume)
            }

            item {
                FadeInRow(alarm.fadeInSeconds, onChange = viewModel::setFadeInSeconds)
            }

            item {
                DismissChallengeRow(alarm.dismissChallenge, onChange = viewModel::setDismissChallenge)
            }

            item {
                SunriseRow(alarm.sunriseMinutes, onChange = viewModel::setSunriseMinutes)
            }

            item {
                SnoozeSection(alarm.snooze, onChange = viewModel::setSnooze)
            }

            item {
                GroupSection(
                    groups = uiState.groups,
                    selectedGroupId = alarm.groupId,
                    onGroupSelected = viewModel::setGroup,
                )
            }

            item {
                SettingRow(
                    title = stringResource(R.string.alarm_persistent),
                    subtitle = stringResource(R.string.alarm_edit_persistent_subtitle),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (alarm.persistent.enabled) {
                            TextButton(onClick = { showPersistentSheet = true }) { Text(stringResource(R.string.action_configure)) }
                        }
                        Switch(
                            checked = alarm.persistent.enabled,
                            onCheckedChange = { viewModel.setPersistent(alarm.persistent.copy(enabled = it)) },
                        )
                    }
                }
            }
        }

        if (showPersistentSheet) {
            PersistentConfigSheet(
                config = alarm.persistent,
                onDismiss = { showPersistentSheet = false },
                onChange = viewModel::setPersistent,
            )
        }
    }
}

@Composable
private fun RepeatDaysSection(
    alarm: Alarm,
    onToggleDay: (DayOfWeek, Boolean) -> Unit,
    onSetRepeatDays: (RepeatDays) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.alarm_edit_repeat), style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RepeatPresetChip(
                label = stringResource(R.string.repeat_every_day),
                selected = alarm.repeatDays.isEveryDay,
                onClick = { onSetRepeatDays(RepeatDays.ALL) },
            )
            RepeatPresetChip(
                label = stringResource(R.string.repeat_weekdays),
                selected = alarm.repeatDays.toSet() == WEEKDAYS,
                onClick = { onSetRepeatDays(RepeatDays.of(WEEKDAYS)) },
            )
            RepeatPresetChip(
                label = stringResource(R.string.repeat_weekends),
                selected = alarm.repeatDays.toSet() == WEEKENDS,
                onClick = { onSetRepeatDays(RepeatDays.of(WEEKENDS)) },
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DayOfWeek.entries) { day ->
                val selected = day in alarm.repeatDays
                FilterChip(
                    selected = selected,
                    onClick = { onToggleDay(day, !selected) },
                    shape = MaterialTheme.shapes.small,
                    label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) },
                )
            }
        }
    }
}

@Composable
private fun RepeatPresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, shape = MaterialTheme.shapes.small, label = { Text(label) })
}

@Composable
private fun VolumeRow(volume: Float, onVolumeChange: (Float) -> Unit) {
    Column {
        Text(stringResource(R.string.alarm_edit_volume), style = MaterialTheme.typography.titleMedium)
        Slider(value = volume, onValueChange = onVolumeChange)
    }
}

@Composable
private fun SnoozeSection(snooze: SnoozeConfig, onChange: (SnoozeConfig) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingRow(title = stringResource(R.string.alarm_edit_snooze)) {
            Switch(checked = snooze.enabled, onCheckedChange = { onChange(snooze.copy(enabled = it)) })
        }
        if (snooze.enabled) {
            StepperRow(
                label = stringResource(R.string.alarm_edit_snooze_duration),
                value = snooze.durationMinutes,
                range = 1..30,
                onChange = { onChange(snooze.copy(durationMinutes = it)) },
            )
            StepperRow(
                label = stringResource(R.string.alarm_edit_snooze_max),
                value = snooze.maxCount ?: 0,
                range = 0..10,
                unlimitedAtZero = true,
                onChange = { onChange(snooze.copy(maxCount = if (it == 0) null else it)) },
            )
        }
    }
}

@Composable
private fun StepperRow(label: String, value: Int, range: IntRange, unlimitedAtZero: Boolean = false, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilledTonalIconButton(
                onClick = { if (value - 1 >= range.first) onChange(value - 1) },
                modifier = Modifier.size(36.dp),
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                if (unlimitedAtZero && value == 0) stringResource(R.string.alarm_edit_unlimited) else value.toString(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            FilledTonalIconButton(
                onClick = { if (value + 1 <= range.last) onChange(value + 1) },
                modifier = Modifier.size(36.dp),
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupSection(
    groups: List<AlarmGroup>,
    selectedGroupId: Long?,
    onGroupSelected: (Long?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = groups.firstOrNull { it.id == selectedGroupId }?.name ?: stringResource(R.string.alarm_edit_group_none)

    Column {
        Text(stringResource(R.string.alarm_edit_group), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = selectedName,
                onValueChange = {},
                readOnly = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.exposedDropdownSize(),
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.alarm_edit_group_none)) },
                    onClick = { onGroupSelected(null); expanded = false },
                )
                groups.forEach { group ->
                    DropdownMenuItem(
                        text = { Text(group.name) },
                        onClick = { onGroupSelected(group.id); expanded = false },
                    )
                }
            }
        }
    }
}
