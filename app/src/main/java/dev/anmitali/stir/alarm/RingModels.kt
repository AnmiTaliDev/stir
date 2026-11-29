package dev.anmitali.stir.alarm

import dev.anmitali.stir.domain.model.DismissChallenge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TIMER_RING_ID_BASE = 1_000_000_000L

fun timerRingId(timerId: Long): Long = TIMER_RING_ID_BASE + timerId

fun isTimerRingId(ringId: Long): Boolean = ringId >= TIMER_RING_ID_BASE

enum class RingPhase { LOUD, QUIET }

data class RingUiState(
    val alarmId: Long,
    val label: String,
    val phase: RingPhase,
    val canStop: Boolean,
    val snoozeEnabled: Boolean,
    val snoozeDurationMinutes: Int,
    val challenge: DismissChallenge,
)

object RingSessionState {
    private val _state = MutableStateFlow<RingUiState?>(null)
    val state: StateFlow<RingUiState?> = _state.asStateFlow()

    fun update(newState: RingUiState?) {
        _state.value = newState
    }
}
