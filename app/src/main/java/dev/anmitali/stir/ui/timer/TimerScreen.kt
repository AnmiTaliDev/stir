package dev.anmitali.stir.ui.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.TimerState
import dev.anmitali.stir.ui.common.PermissionsBanner
import dev.anmitali.stir.ui.common.formatCountdownTime
import dev.anmitali.stir.ui.common.rememberClockReading
import dev.anmitali.stir.ui.common.stirViewModel

private const val REFRESH_PERIOD_MILLIS = 200L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    onOpenSettings: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val viewModel = stirViewModel { app -> TimerViewModel(app.timerRepository, app.timerCoordinator) }
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_timer), style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.title_settings))
                    }
                },
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PermissionsBanner()
            val current = state ?: return@Column
            if (current.isIdle) {
                TimerSetup(durationMillis = current.durationMillis, onStart = viewModel::start)
            } else {
                TimerCountdown(state = current, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun TimerSetup(durationMillis: Long, onStart: (Long) -> Unit) {
    val totalSeconds = (durationMillis / 1000).toInt()
    var hours by rememberSaveable { mutableIntStateOf(totalSeconds / 3600) }
    var minutes by rememberSaveable { mutableIntStateOf(totalSeconds / 60 % 60) }
    var seconds by rememberSaveable { mutableIntStateOf(totalSeconds % 60) }
    val selectedMillis = (hours * 3600L + minutes * 60L + seconds) * 1000L

    DurationPicker(
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        onDurationChange = { newHours, newMinutes, newSeconds ->
            hours = newHours
            minutes = newMinutes
            seconds = newSeconds
        },
        modifier = Modifier.padding(16.dp),
    )
    Button(onClick = { onStart(selectedMillis) }, enabled = selectedMillis > 0) {
        Text(stringResource(R.string.action_start))
    }
}

@Composable
private fun TimerCountdown(state: TimerState, viewModel: TimerViewModel) {
    val now by rememberClockReading(state.isRunning, REFRESH_PERIOD_MILLIS)
    val remaining = state.remainingMillis(now)

    Text(
        text = formatCountdownTime(remaining),
        style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 48.dp),
    )
    Spacer(modifier = Modifier.height(24.dp))
    LinearProgressIndicator(
        progress = { remaining.toFloat() / state.durationMillis },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
    )
    Spacer(modifier = Modifier.height(48.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        FilledTonalButton(onClick = viewModel::reset) { Text(stringResource(R.string.action_reset)) }
        if (state.isRunning) {
            Button(onClick = viewModel::pause) { Text(stringResource(R.string.action_pause)) }
        } else {
            Button(onClick = viewModel::resume) { Text(stringResource(R.string.action_resume)) }
        }
    }
}
