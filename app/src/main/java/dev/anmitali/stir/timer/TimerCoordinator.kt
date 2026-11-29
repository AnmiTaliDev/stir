package dev.anmitali.stir.timer

import android.content.Context
import dev.anmitali.stir.alarm.ExactAlarmPermission
import dev.anmitali.stir.clocknotification.TimerNotifications
import dev.anmitali.stir.data.readClock
import dev.anmitali.stir.data.repository.TimerRepository
import dev.anmitali.stir.domain.model.ActiveTimer
import dev.anmitali.stir.domain.model.ClockReading

class TimerCoordinator(
    private val context: Context,
    private val scheduler: TimerScheduler,
    private val repository: TimerRepository,
) {

    suspend fun start(name: String, durationMillis: Long) {
        if (!ExactAlarmPermission.isGranted(context)) return
        val now = readClock(context)
        val timer = repository.add(
            ActiveTimer(id = 0, name = name, durationMillis = durationMillis, leftMillis = durationMillis, startedAt = now),
        )
        schedule(timer, now)
        TimerNotifications.show(context, timer, now)
    }

    suspend fun resume(timerId: Long) {
        if (!ExactAlarmPermission.isGranted(context)) return
        val now = readClock(context)
        val timer = repository.get(timerId)?.resume(now) ?: return
        repository.update(timer)
        schedule(timer, now)
        TimerNotifications.show(context, timer, now)
    }

    suspend fun pause(timerId: Long) {
        val now = readClock(context)
        val timer = repository.get(timerId)?.pause(now) ?: return
        scheduler.cancel(timerId)
        repository.update(timer)
        TimerNotifications.show(context, timer, now)
    }

    suspend fun remove(timerId: Long) {
        scheduler.cancel(timerId)
        repository.remove(timerId)
        TimerNotifications.cancel(context, timerId)
    }

    suspend fun finish(timerId: Long): ActiveTimer? {
        val timer = repository.get(timerId)?.takeIf { it.isRunning } ?: return null
        repository.remove(timerId)
        TimerNotifications.cancel(context, timerId)
        return timer
    }

    suspend fun restore() {
        val now = readClock(context)
        val canSchedule = ExactAlarmPermission.isGranted(context)
        for (timer in repository.getAll()) {
            if (timer.isRunning && canSchedule) schedule(timer, now)
            TimerNotifications.show(context, timer, now)
        }
    }

    private fun schedule(timer: ActiveTimer, now: ClockReading) {
        scheduler.scheduleExact(timer.id, now.elapsedMillis + timer.remainingMillis(now))
    }
}
