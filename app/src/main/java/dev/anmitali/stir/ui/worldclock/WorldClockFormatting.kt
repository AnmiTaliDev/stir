package dev.anmitali.stir.ui.worldclock

import android.content.Context
import dev.anmitali.stir.R
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.abs

fun formatDayAndOffset(context: Context, local: ZonedDateTime, remote: ZonedDateTime): String {
    val days = ChronoUnit.DAYS.between(local.toLocalDate(), remote.toLocalDate()).toInt()
    val offsetSeconds = remote.offset.totalSeconds - local.offset.totalSeconds
    return context.getString(
        R.string.world_clock_day_and_offset,
        formatDayDifference(context, days),
        formatOffsetDifference(context, offsetSeconds),
    )
}

private fun formatDayDifference(context: Context, days: Int): String = when {
    days == -1 -> context.getString(R.string.world_clock_yesterday)
    days == 0 -> context.getString(R.string.world_clock_today)
    days == 1 -> context.getString(R.string.world_clock_tomorrow)
    days > 0 -> context.resources.getQuantityString(R.plurals.world_clock_days_later, days, days)
    else -> context.resources.getQuantityString(R.plurals.world_clock_days_earlier, -days, -days)
}

private fun formatOffsetDifference(context: Context, seconds: Int): String {
    if (seconds == 0) return context.getString(R.string.world_clock_same_time)
    val totalMinutes = abs(seconds) / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val duration = buildList {
        if (hours > 0) add(context.getString(R.string.duration_hours, hours))
        if (minutes > 0) add(context.getString(R.string.duration_minutes, minutes))
    }.joinToString(" ")
    val template = if (seconds > 0) R.string.world_clock_ahead else R.string.world_clock_behind
    return context.getString(template, duration)
}
