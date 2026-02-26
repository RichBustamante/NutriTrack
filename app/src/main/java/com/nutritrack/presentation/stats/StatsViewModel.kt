package com.nutritrack.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.domain.model.DayNutrition
import com.nutritrack.domain.usecase.GetNutritionStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

enum class StatsRange(val label: String, val days: Long) {
    WEEK("7 days", 7),
    TWO_WEEKS("14 days", 14),
    MONTH("30 days", 30),
}

data class StatsUiState(
    val range: StatsRange = StatsRange.WEEK,
    val stats: List<DayNutrition> = emptyList(),
    val isLoading: Boolean = true,
    val avgCalories: Double = 0.0,
    val avgProtein: Double = 0.0,
    val avgFat: Double = 0.0,
    val avgCarbs: Double = 0.0,
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getNutritionStatsUseCase: GetNutritionStatsUseCase,
) : ViewModel() {

    private val _range = MutableStateFlow(StatsRange.WEEK)

    val uiState: StateFlow<StatsUiState> = _range.flatMapLatest { range ->
        val today = LocalDate.now().toEpochDay()
        val start = today - range.days + 1
        getNutritionStatsUseCase(start, today).map { stats ->
            val n = stats.size.coerceAtLeast(1)
            StatsUiState(
                range = range,
                stats = stats,
                isLoading = false,
                avgCalories = stats.sumOf { it.calories } / n,
                avgProtein = stats.sumOf { it.protein } / n,
                avgFat = stats.sumOf { it.fat } / n,
                avgCarbs = stats.sumOf { it.carbohydrates } / n,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun onRangeChange(range: StatsRange) { _range.value = range }
}
