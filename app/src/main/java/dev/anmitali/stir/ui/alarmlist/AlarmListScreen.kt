package dev.anmitali.stir.ui.alarmlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.Alarm
import dev.anmitali.stir.ui.common.PermissionsBanner
import dev.anmitali.stir.ui.common.formatAlarmTime
import dev.anmitali.stir.ui.common.formatRepeatDays
import dev.anmitali.stir.ui.common.stirViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmListScreen(
    onAddAlarm: () -> Unit,
    onEditAlarm: (Long) -> Unit,
    onOpenGroups: () -> Unit,
    onOpenSettings: () -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    val viewModel = stirViewModel { app ->
        AlarmListViewModel(app.alarmRepository, app.alarmGroupRepository, app.schedulingCoordinator)
    }
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.alarm_list_title), style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onOpenGroups) {
                        Icon(Icons.Filled.Groups, contentDescription = stringResource(R.string.alarm_list_groups))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.title_settings))
                    }
                },
            )
        },
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddAlarm,
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.alarm_list_add))
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            PermissionsBanner()
            NextAlarmHeader(uiState.alarms)
            if (uiState.alarms.isEmpty()) {
                EmptyAlarmList(PaddingValues())
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(uiState.alarms, key = { it.id }) { alarm ->
                        AlarmListItem(
                            alarm = alarm,
                            groupName = alarm.groupId?.let { uiState.groupsById[it]?.name },
                            onToggle = { enabled -> viewModel.setEnabled(alarm, enabled) },
                            onClick = { onEditAlarm(alarm.id) },
                            onSkipNext = { viewModel.skipNext(alarm) },
                            onUndoSkip = { viewModel.undoSkip(alarm) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAlarmList(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.alarm_list_empty), style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            stringResource(R.string.alarm_list_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AlarmListItem(
    alarm: Alarm,
    groupName: String?,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onSkipNext: () -> Unit,
    onUndoSkip: () -> Unit,
) {
    val context = LocalContext.current
    val persistentLabel = stringResource(R.string.alarm_persistent)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (alarm.enabled) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatAlarmTime(context, alarm.hour, alarm.minute),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (alarm.enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                )
                val subtitle = buildList {
                    if (alarm.label.isNotBlank()) add(alarm.label)
                    add(formatRepeatDays(context, alarm.repeatDays))
                    if (alarm.persistent.enabled) add(persistentLabel)
                    groupName?.let { add(it) }
                }.joinToString(" · ")
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (alarm.enabled && alarm.isRepeating && !alarm.isSnoozed) {
                    SkipButton(alarm = alarm, onSkipNext = onSkipNext, onUndoSkip = onUndoSkip)
                }
            }
            Switch(
                checked = alarm.enabled,
                onCheckedChange = onToggle,
            )
        }
    }
}

@Composable
private fun SkipButton(alarm: Alarm, onSkipNext: () -> Unit, onUndoSkip: () -> Unit) {
    val skippedUntil = alarm.skippedUntilMillis
    val isSkipped = skippedUntil != null && skippedUntil > System.currentTimeMillis()
    TextButton(onClick = if (isSkipped) onUndoSkip else onSkipNext, contentPadding = PaddingValues(0.dp)) {
        Text(stringResource(if (isSkipped) R.string.alarm_undo_skip else R.string.alarm_skip_next))
    }
}
