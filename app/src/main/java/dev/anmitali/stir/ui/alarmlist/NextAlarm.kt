package dev.anmitali.stir.ui.alarmlist

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.Alarm
import dev.anmitali.stir.domain.model.nextRingAtMillis
import dev.anmitali.stir.ui.worldclock.rememberCurrentMinute

@Composable
fun NextAlarmHeader(alarms: List<Alarm>) {
    val context = LocalContext.current
    val now by rememberCurrentMinute()
    val nowMillis = now.toInstant().toEpochMilli()
    val next = nextRingAtMillis(alarms, nowMillis) ?: return
    Text(
        text = stringResource(R.string.next_alarm_in, formatTimeUntil(context, next - nowMillis)),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
    )
}

private fun formatTimeUntil(context: Context, millis: Long): String {
    val totalMinutes = ((millis + 59_999) / 60_000).toInt()
    val days = totalMinutes / (24 * 60)
    val hours = totalMinutes / 60 % 24
    val minutes = totalMinutes % 60
    return buildList {
        if (days > 0) add(context.getString(R.string.duration_days, days))
        if (hours > 0) add(context.getString(R.string.duration_hours, hours))
        if (minutes > 0) add(context.getString(R.string.duration_minutes, minutes))
    }.joinToString(" ")
}
