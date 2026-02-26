package com.nutritrack.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.MealType
import com.nutritrack.domain.usecase.GetFoodByBarcodeUseCase
import com.nutritrack.domain.usecase.LogFoodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ScannerUiState(
    val isScanning: Boolean = true,
    val isLookingUp: Boolean = false,
    val scannedBarcode: String? = null,
    val foundFood: FoodItem? = null,
    val notFound: Boolean = false,
    val massGrams: String = "100",
    val logSuccess: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val getFoodByBarcodeUseCase: GetFoodByBarcodeUseCase,
    private val logFoodUseCase: LogFoodUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun onBarcodeDetected(barcode: String) {
        if (_uiState.value.isLookingUp || _uiState.value.scannedBarcode == barcode) return
        _uiState.update { it.copy(scannedBarcode = barcode, isScanning = false, isLookingUp = true) }
        viewModelScope.launch {
            val food = getFoodByBarcodeUseCase(barcode)
            if (food != null) {
                _uiState.update { it.copy(foundFood = food, isLookingUp = false) }
            } else {
                _uiState.update { it.copy(notFound = true, isLookingUp = false) }
            }
        }
    }

    fun onMassChange(mass: String) = _uiState.update { it.copy(massGrams = mass) }

    fun onLogFood(date: LocalDate = LocalDate.now()) {
        val state = _uiState.value
        val food = state.foundFood ?: return
        val mass = state.massGrams.toDoubleOrNull()
        if (mass == null || mass <= 0) {
            _uiState.update { it.copy(error = "Please enter a valid mass") }
            return
        }
        viewModelScope.launch {
            try {
                logFoodUseCase(food, mass, date.toEpochDay(), MealType.UNSPECIFIED)
                _uiState.update { it.copy(logSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun onRescan() = _uiState.update { ScannerUiState() }
}
