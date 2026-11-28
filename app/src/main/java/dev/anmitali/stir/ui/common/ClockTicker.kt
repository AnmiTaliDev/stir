package dev.anmitali.stir.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import dev.anmitali.stir.data.readClock
import dev.anmitali.stir.domain.model.ClockReading
import kotlinx.coroutines.delay

@Composable
fun rememberClockReading(running: Boolean, periodMillis: Long): State<ClockReading> {
    val context = LocalContext.current
    return produceState(initialValue = readClock(context), running, periodMillis) {
        value = readClock(context)
        while (running) {
            delay(periodMillis)
            value = readClock(context)
        }
    }
}
