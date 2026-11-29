package dev.anmitali.stir.domain.model

const val DEFAULT_TIMER_DURATION_MILLIS = 5 * 60 * 1000L

data class ActiveTimer(
    val id: Long,
    val name: String,
    val durationMillis: Long,
    val leftMillis: Long,
    val startedAt: ClockReading?,
) {
    val isRunning: Boolean get() = startedAt != null

    fun remainingMillis(now: ClockReading): Long =
        (leftMillis - (startedAt?.millisUntil(now) ?: 0)).coerceAtLeast(0)

    fun pause(now: ClockReading): ActiveTimer =
        if (isRunning) copy(leftMillis = remainingMillis(now), startedAt = null) else this

    fun resume(now: ClockReading): ActiveTimer = if (isRunning) this else copy(startedAt = now)
}
