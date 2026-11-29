package dev.anmitali.stir.ui.timer

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R

private data class TimerPreset(@StringRes val nameRes: Int, val minutes: Int)

private val PRESETS = listOf(
    TimerPreset(R.string.timer_preset_tea, 3),
    TimerPreset(R.string.timer_preset_eggs, 7),
    TimerPreset(R.string.timer_preset_pasta, 10),
    TimerPreset(R.string.timer_preset_break, 15),
    TimerPreset(R.string.timer_preset_focus, 25),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerSetup(
    lastDurationMillis: Long,
    onStart: (name: String, durationMillis: Long) -> Unit,
    onCancel: (() -> Unit)?,
) {
    val totalSeconds = (lastDurationMillis / 1000).toInt()
    var hours by rememberSaveable { mutableIntStateOf(totalSeconds / 3600) }
    var minutes by rememberSaveable { mutableIntStateOf(totalSeconds / 60 % 60) }
    var seconds by rememberSaveable { mutableIntStateOf(totalSeconds % 60) }
    var name by rememberSaveable { mutableStateOf("") }
    val selectedMillis = (hours * 3600L + minutes * 60L + seconds) * 1000L

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DurationPicker(
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            onDurationChange = { newHours, newMinutes, newSeconds ->
                hours = newHours
                minutes = newMinutes
                seconds = newSeconds
            },
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.timer_name)) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (onCancel != null) {
                TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
            }
            Button(onClick = { onStart(name, selectedMillis) }, enabled = selectedMillis > 0) {
                Text(stringResource(R.string.action_start))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PRESETS.forEach { preset ->
                val presetName = stringResource(preset.nameRes)
                AssistChip(
                    onClick = { onStart(presetName, preset.minutes * 60_000L) },
                    label = { Text("$presetName, ${stringResource(R.string.duration_minutes, preset.minutes)}") },
                )
            }
        }
    }
}
