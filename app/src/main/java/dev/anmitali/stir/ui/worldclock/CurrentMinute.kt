package dev.anmitali.stir.ui.worldclock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

@Composable
fun rememberCurrentMinute(): State<ZonedDateTime> =
    produceState(initialValue = currentMinute()) {
        while (true) {
            value = currentMinute()
            delay(1_000)
        }
    }

private fun currentMinute(): ZonedDateTime = ZonedDateTime.now().truncatedTo(ChronoUnit.MINUTES)
