package dev.anmitali.stir.ui.stopwatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anmitali.stir.data.repository.StopwatchRepository
import dev.anmitali.stir.domain.model.StopwatchState
import dev.anmitali.stir.stopwatch.StopwatchController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StopwatchViewModel(
    repository: StopwatchRepository,
    private val controller: StopwatchController,
) : ViewModel() {

    val state: StateFlow<StopwatchState> = repository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StopwatchState())

    fun start() {
        viewModelScope.launch { controller.start() }
    }

    fun pause() {
        viewModelScope.launch { controller.pause() }
    }

    fun lap() {
        viewModelScope.launch { controller.lap() }
    }

    fun reset() {
        viewModelScope.launch { controller.reset() }
    }
}
