package dev.anmitali.stir.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anmitali.stir.data.repository.TimerRepository
import dev.anmitali.stir.domain.model.ActiveTimer
import dev.anmitali.stir.timer.TimerCoordinator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimerUiState(val timers: List<ActiveTimer>, val lastDurationMillis: Long)

class TimerViewModel(
    repository: TimerRepository,
    private val coordinator: TimerCoordinator,
) : ViewModel() {

    val uiState: StateFlow<TimerUiState?> =
        combine(repository.observeAll(), repository.observeLastDuration(), ::TimerUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun start(name: String, durationMillis: Long) {
        viewModelScope.launch { coordinator.start(name.trim(), durationMillis) }
    }

    fun pause(timerId: Long) {
        viewModelScope.launch { coordinator.pause(timerId) }
    }

    fun resume(timerId: Long) {
        viewModelScope.launch { coordinator.resume(timerId) }
    }

    fun remove(timerId: Long) {
        viewModelScope.launch { coordinator.remove(timerId) }
    }
}
