package dev.anmitali.stir.ui.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.ui.common.PermissionsBanner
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
    val uiState by viewModel.uiState.collectAsState()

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
            val current = uiState ?: return@Column
            TimerContent(state = current, viewModel = viewModel)
        }
    }
}

@Composable
private fun TimerContent(state: TimerUiState, viewModel: TimerViewModel) {
    var adding by rememberSaveable { mutableStateOf(false) }
    val now by rememberClockReading(state.timers.any { it.isRunning }, REFRESH_PERIOD_MILLIS)

    if (adding || state.timers.isEmpty()) {
        TimerSetup(
            lastDurationMillis = state.lastDurationMillis,
            onStart = { name, durationMillis ->
                viewModel.start(name, durationMillis)
                adding = false
            },
            onCancel = if (state.timers.isEmpty()) null else ({ adding = false }),
        )
    } else {
        FilledTonalButton(onClick = { adding = true }, modifier = Modifier.padding(vertical = 12.dp)) {
            Text(stringResource(R.string.timer_add))
        }
    }
    Column(
        modifier = Modifier.padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.timers.forEach { timer ->
            TimerCard(
                timer = timer,
                remainingMillis = timer.remainingMillis(now),
                onPause = { viewModel.pause(timer.id) },
                onResume = { viewModel.resume(timer.id) },
                onRemove = { viewModel.remove(timer.id) },
            )
        }
    }
}
