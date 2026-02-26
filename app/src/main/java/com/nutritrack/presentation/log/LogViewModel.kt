package com.nutritrack.presentation.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.domain.model.FoodLog
import com.nutritrack.domain.usecase.DeleteLogUseCase
import com.nutritrack.domain.usecase.GetDailyLogsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class LogUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val logs: List<FoodLog> = emptyList(),
    val isLoading: Boolean = false,
    val totalCalories: Double = 0.0,
    val totalProtein: Double = 0.0,
    val totalFat: Double = 0.0,
    val totalCarbs: Double = 0.0,
)

@HiltViewModel
class LogViewModel @Inject constructor(
    private val getDailyLogsUseCase: GetDailyLogsUseCase,
    private val deleteLogUseCase: DeleteLogUseCase,
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<LogUiState> = _selectedDate.flatMapLatest { date ->
        getDailyLogsUseCase(date.toEpochDay()).map { logs ->
            LogUiState(
                selectedDate = date,
                logs = logs,
                isLoading = false,
                totalCalories = logs.sumOf { it.calories },
                totalProtein = logs.sumOf { it.protein },
                totalFat = logs.sumOf { it.fat },
                totalCarbs = logs.sumOf { it.carbohydrates },
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LogUiState())

    fun onDateChanged(date: LocalDate) {
        _selectedDate.value = date
    }

    fun onDeleteLog(logId: Long) {
        viewModelScope.launch { deleteLogUseCase(logId) }
    }
}
