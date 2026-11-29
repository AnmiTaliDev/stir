package dev.anmitali.stir.ui.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.ActiveTimer
import dev.anmitali.stir.ui.common.formatCountdownTime

@Composable
fun TimerCard(
    timer: ActiveTimer,
    remainingMillis: Long,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                timer.name.ifBlank { stringResource(R.string.notification_timer_title) },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = formatCountdownTime(remainingMillis),
                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
            )
            LinearProgressIndicator(
                progress = { remainingMillis.toFloat() / timer.durationMillis },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                TextButton(onClick = onRemove) { Text(stringResource(R.string.action_cancel)) }
                if (timer.isRunning) {
                    Button(onClick = onPause) { Text(stringResource(R.string.action_pause)) }
                } else {
                    Button(onClick = onResume) { Text(stringResource(R.string.action_resume)) }
                }
            }
        }
    }
}
