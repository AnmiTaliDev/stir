package dev.anmitali.stir.ui.alarmedit

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.DismissChallenge

private const val MAX_FADE_IN_SECONDS = 120
private val SUNRISE_OPTIONS_MINUTES = listOf(0, 5, 10, 15, 30)

@Composable
fun FadeInRow(seconds: Int, onChange: (Int) -> Unit) {
    Column {
        Text(stringResource(R.string.alarm_edit_fade_in), style = MaterialTheme.typography.titleMedium)
        Text(
            text = if (seconds == 0) stringResource(R.string.option_off) else stringResource(R.string.value_seconds, seconds),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = seconds.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 0f..MAX_FADE_IN_SECONDS.toFloat(),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DismissChallengeRow(selected: DismissChallenge, onChange: (DismissChallenge) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.alarm_edit_challenge), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DismissChallenge.entries.forEach { challenge ->
                FilterChip(
                    selected = challenge == selected,
                    onClick = { onChange(challenge) },
                    shape = MaterialTheme.shapes.small,
                    label = { Text(stringResource(challenge.labelRes())) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SunriseRow(minutes: Int, onChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.alarm_edit_sunrise), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.alarm_edit_sunrise_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SUNRISE_OPTIONS_MINUTES.forEach { option ->
                FilterChip(
                    selected = option == minutes,
                    onClick = { onChange(option) },
                    shape = MaterialTheme.shapes.small,
                    label = {
                        Text(
                            if (option == 0) stringResource(R.string.option_off)
                            else stringResource(R.string.duration_minutes, option),
                        )
                    },
                )
            }
        }
    }
}

@StringRes
private fun DismissChallenge.labelRes(): Int = when (this) {
    DismissChallenge.NONE -> R.string.option_off
    DismissChallenge.MATH -> R.string.challenge_math
    DismissChallenge.SHAKE -> R.string.challenge_shake
}
