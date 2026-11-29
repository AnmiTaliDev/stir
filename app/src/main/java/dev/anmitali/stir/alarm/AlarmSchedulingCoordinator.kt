package dev.anmitali.stir.alarm

import dev.anmitali.stir.data.repository.AlarmRepository
import dev.anmitali.stir.domain.model.Alarm
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime


class AlarmSchedulingCoordinator(
    private val scheduler: AlarmScheduler,
    private val repository: AlarmRepository,
) {

    suspend fun scheduleAlarm(alarm: Alarm, from: ZonedDateTime = ZonedDateTime.now()) {
        if (!alarm.enabled) {
            cancelAlarm(alarm.id)
            return
        }
        val skipped = alarm.skippedUntilMillis?.toZonedDateTime(from.zone)
        val start = if (skipped != null && skipped.isAfter(from)) skipped else from
        scheduleOccurrence(alarm, AlarmScheduler.nextTriggerAfter(alarm, start))
    }

    private suspend fun scheduleOccurrence(alarm: Alarm, at: ZonedDateTime) {
        val atMillis = at.toEpochMillis()
        scheduler.scheduleExact(alarm.id, atMillis)
        if (alarm.sunriseMinutes > 0) {
            val sunriseAt = at.minusMinutes(alarm.sunriseMinutes.toLong()).toEpochMillis()
            scheduler.scheduleSunrise(alarm.id, maxOf(sunriseAt, System.currentTimeMillis() + 1000), atMillis)
        } else {
            scheduler.cancelSunrise(alarm.id)
        }
        repository.setNextTrigger(alarm.id, atMillis)
    }

    suspend fun skipNext(alarm: Alarm) {
        val next = alarm.nextTriggerAtMillis ?: return
        repository.setSkippedUntil(alarm.id, next)
        scheduleAlarm(alarm.copy(skippedUntilMillis = next))
    }

    suspend fun undoSkip(alarm: Alarm) {
        repository.setSkippedUntil(alarm.id, null)
        scheduleAlarm(alarm.copy(skippedUntilMillis = null))
    }

    suspend fun cancelAlarm(alarmId: Long) {
        scheduler.cancel(alarmId)
        repository.setNextTrigger(alarmId, null)
    }

    suspend fun rescheduleAfterFiring(alarm: Alarm, now: ZonedDateTime = ZonedDateTime.now()) {
        if (alarm.isRepeating) {
            scheduleAlarm(alarm, now)
        } else {
            scheduler.cancel(alarm.id)
            repository.setEnabled(alarm.id, false)
            repository.setNextTrigger(alarm.id, null)
        }
    }

    suspend fun scheduleSnooze(
        alarmId: Long,
        durationMinutes: Int,
        snoozeCount: Int,
        now: ZonedDateTime = ZonedDateTime.now()
    ) {
        val triggerAt = now.plusMinutes(durationMinutes.toLong())
        scheduler.scheduleExact(alarmId, triggerAt.toEpochMillis())
        repository.setSnoozeState(alarmId, triggerAt.toEpochMillis(), snoozeCount)
    }

    suspend fun resetSnooze(alarmId: Long) {
        repository.setSnoozeState(alarmId, null, 0)
    }

    suspend fun clearSnoozeMarker(alarmId: Long) {
        repository.clearSnoozedUntilMarker(alarmId)
    }

    suspend fun cascadeGroupDismiss(dismissedAlarm: Alarm, zone: ZoneId = ZoneId.systemDefault()) {
        val groupId = dismissedAlarm.groupId ?: return
        val today = LocalDate.now(zone)
        val siblings = repository.getEnabledGroupSiblings(groupId, dismissedAlarm.id)
        for (sibling in siblings) {
            val nextTriggerMillis = sibling.nextTriggerAtMillis ?: continue
            val nextDate = nextTriggerMillis.toZonedDateTime(zone).toLocalDate()
            if (nextDate != today) continue

            scheduler.cancel(sibling.id)
            if (sibling.isRepeating) {
                scheduleOccurrence(sibling, AlarmScheduler.nextTriggerAfterDate(sibling, today, zone))
            } else {
                repository.setEnabled(sibling.id, false)
                repository.setNextTrigger(sibling.id, null)
            }
        }
    }

    suspend fun rescheduleAllEnabled(now: ZonedDateTime = ZonedDateTime.now()) {
        for (alarm in repository.getAllEnabled()) {
            val snoozedUntil = alarm.snoozedUntilMillis
            if (snoozedUntil != null && snoozedUntil > now.toEpochMillis()) {
                scheduler.scheduleExact(alarm.id, snoozedUntil)
            } else {
                if (alarm.isSnoozed) resetSnooze(alarm.id)
                scheduleAlarm(alarm, now)
            }
        }
    }
}
