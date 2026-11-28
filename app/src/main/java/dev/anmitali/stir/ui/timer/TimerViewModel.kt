package dev.anmitali.stir.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anmitali.stir.data.repository.TimerRepository
import dev.anmitali.stir.domain.model.TimerState
import dev.anmitali.stir.timer.TimerCoordinator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TimerViewModel(
    repository: TimerRepository,
    private val coordinator: TimerCoordinator,
) : ViewModel() {

    val state: StateFlow<TimerState?> = repository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun start(durationMillis: Long) {
        viewModelScope.launch { coordinator.start(durationMillis) }
    }

    fun pause() {
        viewModelScope.launch { coordinator.pause() }
    }

    fun resume() {
        viewModelScope.launch { coordinator.resume() }
    }

    fun reset() {
        viewModelScope.launch { coordinator.reset() }
    }
}
