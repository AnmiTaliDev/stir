package dev.anmitali.stir.timer

import android.content.Context
import dev.anmitali.stir.alarm.ExactAlarmPermission
import dev.anmitali.stir.data.readClock
import dev.anmitali.stir.data.repository.TimerRepository
import dev.anmitali.stir.domain.model.ClockReading
import dev.anmitali.stir.domain.model.TimerState

class TimerCoordinator(
    private val context: Context,
    private val scheduler: TimerScheduler,
    private val repository: TimerRepository,
) {

    suspend fun start(durationMillis: Long) {
        if (!ExactAlarmPermission.isGranted(context)) return
        val now = readClock(context)
        saveAndSchedule(repository.get().start(durationMillis, now), now)
    }

    suspend fun resume() {
        if (!ExactAlarmPermission.isGranted(context)) return
        val now = readClock(context)
        saveAndSchedule(repository.get().resume(now), now)
    }

    suspend fun pause() {
        scheduler.cancel()
        repository.save(repository.get().pause(readClock(context)))
    }

    suspend fun reset() {
        scheduler.cancel()
        repository.save(repository.get().reset())
    }

    suspend fun finish(): Boolean {
        val state = repository.get()
        if (!state.isRunning) return false
        repository.save(state.reset())
        return true
    }

    suspend fun restore() {
        if (!ExactAlarmPermission.isGranted(context)) return
        val state = repository.get()
        if (!state.isRunning) return
        val now = readClock(context)
        scheduler.scheduleExact(now.elapsedMillis + state.remainingMillis(now))
    }

    private suspend fun saveAndSchedule(state: TimerState, now: ClockReading) {
        if (!state.isRunning) return
        repository.save(state)
        scheduler.scheduleExact(now.elapsedMillis + state.remainingMillis(now))
    }
}
