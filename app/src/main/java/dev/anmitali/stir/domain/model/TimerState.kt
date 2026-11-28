package dev.anmitali.stir.domain.model

const val DEFAULT_TIMER_DURATION_MILLIS = 5 * 60 * 1000L

data class TimerState(
    val durationMillis: Long = DEFAULT_TIMER_DURATION_MILLIS,
    val leftMillis: Long? = null,
    val startedAt: ClockReading? = null,
) {
    val isRunning: Boolean get() = startedAt != null
    val isIdle: Boolean get() = leftMillis == null

    fun remainingMillis(now: ClockReading): Long {
        val left = leftMillis ?: return durationMillis
        return (left - (startedAt?.millisUntil(now) ?: 0)).coerceAtLeast(0)
    }

    fun start(durationMillis: Long, now: ClockReading): TimerState =
        TimerState(durationMillis = durationMillis, leftMillis = durationMillis, startedAt = now)

    fun pause(now: ClockReading): TimerState =
        if (isRunning) copy(leftMillis = remainingMillis(now), startedAt = null) else this

    fun resume(now: ClockReading): TimerState =
        if (!isRunning && !isIdle) copy(startedAt = now) else this

    fun reset(): TimerState = TimerState(durationMillis = durationMillis)
}
