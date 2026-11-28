package dev.anmitali.stir.ui.common

import java.util.Locale

fun formatStopwatchTime(millis: Long): String {
    val centiseconds = millis / 10 % 100
    return "${formatSeconds(millis / 1000)}.${String.format(Locale.getDefault(), "%02d", centiseconds)}"
}

fun formatCountdownTime(millis: Long): String = formatSeconds((millis + 999) / 1000)

private fun formatSeconds(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = totalSeconds / 60 % 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
}
