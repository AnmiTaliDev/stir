package dev.anmitali.stir.domain.model

fun nextRingAtMillis(alarms: List<Alarm>, nowMillis: Long): Long? =
    alarms.filter { it.enabled }
        .mapNotNull { it.snoozedUntilMillis ?: it.nextTriggerAtMillis }
        .filter { it > nowMillis }
        .minOrNull()
