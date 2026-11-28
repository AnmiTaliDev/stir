package dev.anmitali.stir.ui.stopwatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anmitali.stir.data.repository.StopwatchRepository
import dev.anmitali.stir.domain.model.StopwatchState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StopwatchViewModel(private val repository: StopwatchRepository) : ViewModel() {

    val state: StateFlow<StopwatchState> = repository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StopwatchState())

    fun start() {
        viewModelScope.launch { repository.start() }
    }

    fun pause() {
        viewModelScope.launch { repository.pause() }
    }

    fun lap() {
        viewModelScope.launch { repository.lap() }
    }

    fun reset() {
        viewModelScope.launch { repository.reset() }
    }
}
