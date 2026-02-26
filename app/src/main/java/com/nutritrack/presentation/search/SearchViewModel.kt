package com.nutritrack.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.MealType
import com.nutritrack.domain.usecase.LogFoodUseCase
import com.nutritrack.domain.usecase.SearchFoodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: List<FoodItem> = emptyList(),
    val isSearching: Boolean = false,
    val selectedFood: FoodItem? = null,
    val massGrams: String = "100",
    val selectedMealType: MealType = MealType.UNSPECIFIED,
    val logSuccess: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchFoodUseCase: SearchFoodUseCase,
    private val logFoodUseCase: LogFoodUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(results = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(400) // debounce
            _uiState.update { it.copy(isSearching = true) }
            val results = searchFoodUseCase(query)
            _uiState.update { it.copy(results = results, isSearching = false) }
        }
    }

    fun onFoodSelected(food: FoodItem) {
        _uiState.update { it.copy(selectedFood = food, massGrams = "100") }
    }

    fun onMassChange(mass: String) {
        _uiState.update { it.copy(massGrams = mass) }
    }

    fun onMealTypeChange(mealType: MealType) {
        _uiState.update { it.copy(selectedMealType = mealType) }
    }

    fun onLogFood(date: LocalDate = LocalDate.now()) {
        val state = _uiState.value
        val food = state.selectedFood ?: return
        val mass = state.massGrams.toDoubleOrNull()
        if (mass == null || mass <= 0) {
            _uiState.update { it.copy(error = "Please enter a valid mass") }
            return
        }
        viewModelScope.launch {
            try {
                logFoodUseCase(food, mass, date.toEpochDay(), state.selectedMealType)
                _uiState.update { it.copy(logSuccess = true, selectedFood = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun onDismissError() = _uiState.update { it.copy(error = null) }
    fun onDismissSuccess() = _uiState.update { it.copy(logSuccess = false) }
}
