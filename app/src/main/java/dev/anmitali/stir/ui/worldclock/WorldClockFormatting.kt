package dev.anmitali.stir.ui.worldclock

import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.abs

fun formatDayAndOffset(local: ZonedDateTime, remote: ZonedDateTime): String {
    val day = formatDayDifference(ChronoUnit.DAYS.between(local.toLocalDate(), remote.toLocalDate()))
    val offset = formatOffsetDifference(remote.offset.totalSeconds - local.offset.totalSeconds)
    return "$day, $offset"
}

private fun formatDayDifference(days: Long): String = when (days) {
    -1L -> "Yesterday"
    0L -> "Today"
    1L -> "Tomorrow"
    else -> if (days > 0) "+$days days" else "$days days"
}

private fun formatOffsetDifference(seconds: Int): String {
    if (seconds == 0) return "same time"
    val totalMinutes = abs(seconds) / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val duration = buildList {
        if (hours > 0) add("$hours h")
        if (minutes > 0) add("$minutes min")
    }.joinToString(" ")
    return if (seconds > 0) "$duration ahead" else "$duration behind"
}
