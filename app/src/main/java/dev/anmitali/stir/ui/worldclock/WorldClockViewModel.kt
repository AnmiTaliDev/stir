package dev.anmitali.stir.ui.worldclock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anmitali.stir.data.repository.WorldClockRepository
import dev.anmitali.stir.domain.model.WorldCity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorldClockViewModel(private val repository: WorldClockRepository) : ViewModel() {

    val cities: StateFlow<List<WorldCity>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun remove(city: WorldCity) {
        viewModelScope.launch { repository.remove(city) }
    }
}
