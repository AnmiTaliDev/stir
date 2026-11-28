package dev.anmitali.stir.ui.stopwatch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.domain.model.StopwatchState
import dev.anmitali.stir.ui.common.formatStopwatchTime
import dev.anmitali.stir.ui.common.rememberClockReading
import dev.anmitali.stir.ui.common.stirViewModel

private const val REFRESH_PERIOD_MILLIS = 30L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    onOpenSettings: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val viewModel = stirViewModel { app -> StopwatchViewModel(app.stopwatchRepository) }
    val state by viewModel.state.collectAsState()
    val now by rememberClockReading(state.isRunning, REFRESH_PERIOD_MILLIS)
    val elapsed = state.elapsedMillis(now)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stopwatch", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
        bottomBar = bottomBar,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = formatStopwatchTime(elapsed),
                style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 48.dp),
            )
            StopwatchControls(state = state, viewModel = viewModel)
            LapList(laps = state.lapsMillis, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StopwatchControls(state: StopwatchState, viewModel: StopwatchViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        if (state.isRunning) {
            FilledTonalButton(onClick = viewModel::lap) { Text("Lap") }
            Button(onClick = viewModel::pause) { Text("Pause") }
        } else {
            if (state.accumulatedMillis > 0) {
                FilledTonalButton(onClick = viewModel::reset) { Text("Reset") }
            }
            Button(onClick = viewModel::start) { Text(if (state.accumulatedMillis > 0) "Resume" else "Start") }
        }
    }
}

@Composable
private fun LapList(laps: List<Long>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
        items(laps.size, key = { laps.size - it }) { position ->
            val index = laps.lastIndex - position
            val split = laps[index] - (laps.getOrNull(index - 1) ?: 0)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Lap ${index + 1}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "+${formatStopwatchTime(split)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(formatStopwatchTime(laps[index]), style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider()
        }
    }
}
