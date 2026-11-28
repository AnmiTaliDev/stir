package dev.anmitali.stir.ui.worldclock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.anmitali.stir.data.repository.WorldClockRepository
import dev.anmitali.stir.domain.model.WorldCity
import dev.anmitali.stir.domain.model.availableWorldCities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CityPickerUiState(
    val query: String = "",
    val candidates: List<WorldCity> = emptyList(),
    val saved: Boolean = false,
)

class CityPickerViewModel(private val repository: WorldClockRepository) : ViewModel() {

    private val allCities = availableWorldCities()
    private val query = MutableStateFlow("")
    private val savedSignal = MutableStateFlow(false)

    val uiState: StateFlow<CityPickerUiState> = combine(
        query,
        repository.observeAll(),
        savedSignal,
    ) { text, added, saved ->
        CityPickerUiState(query = text, candidates = allCities - added.toSet(), saved = saved)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CityPickerUiState())

    fun setQuery(text: String) {
        query.value = text
    }

    fun add(city: WorldCity) {
        viewModelScope.launch {
            repository.add(city)
            savedSignal.value = true
        }
    }
}
