package dev.anmitali.stir.domain.model

data class StopwatchState(
    val accumulatedMillis: Long = 0,
    val startedAt: ClockReading? = null,
    val lapsMillis: List<Long> = emptyList(),
) {
    val isRunning: Boolean get() = startedAt != null

    fun elapsedMillis(now: ClockReading): Long = accumulatedMillis + (startedAt?.millisUntil(now) ?: 0)

    fun start(now: ClockReading): StopwatchState = if (isRunning) this else copy(startedAt = now)

    fun pause(now: ClockReading): StopwatchState =
        if (isRunning) copy(accumulatedMillis = elapsedMillis(now), startedAt = null) else this

    fun lap(now: ClockReading): StopwatchState =
        if (isRunning) copy(lapsMillis = lapsMillis + elapsedMillis(now)) else this
}
