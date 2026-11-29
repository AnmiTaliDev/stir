package dev.anmitali.stir.stopwatch

import android.content.Context
import dev.anmitali.stir.clocknotification.StopwatchNotifications
import dev.anmitali.stir.data.readClock
import dev.anmitali.stir.data.repository.StopwatchRepository
import dev.anmitali.stir.domain.model.StopwatchState
import kotlinx.coroutines.flow.first

class StopwatchController(
    private val context: Context,
    private val repository: StopwatchRepository,
) {

    suspend fun start() {
        repository.start()
        restore()
    }

    suspend fun pause() {
        repository.pause()
        restore()
    }

    suspend fun lap() {
        repository.lap()
    }

    suspend fun reset() {
        repository.reset()
        StopwatchNotifications.show(context, StopwatchState(), readClock(context))
    }

    suspend fun restore() {
        StopwatchNotifications.show(context, repository.observe().first(), readClock(context))
    }
}
