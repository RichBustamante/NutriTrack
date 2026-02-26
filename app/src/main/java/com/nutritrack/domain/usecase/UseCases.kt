package com.nutritrack.domain.usecase

import com.nutritrack.domain.model.DayNutrition
import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.FoodLog
import com.nutritrack.domain.model.MealType
import com.nutritrack.domain.repository.FoodLogRepository
import com.nutritrack.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SearchFoodUseCase @Inject constructor(
    private val foodRepository: FoodRepository
) {
    suspend operator fun invoke(query: String): List<FoodItem> =
        foodRepository.searchFoodByName(query)
}

class GetFoodByBarcodeUseCase @Inject constructor(
    private val foodRepository: FoodRepository
) {
    suspend operator fun invoke(barcode: String): FoodItem? =
        foodRepository.getFoodByBarcode(barcode)
}

class LogFoodUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository,
    private val foodRepository: FoodRepository
) {
    suspend operator fun invoke(
        foodItem: FoodItem,
        massGrams: Double,
        dateEpochDay: Long,
        mealType: MealType = MealType.UNSPECIFIED
    ): Long {
        // Ensure food item is persisted
        val itemId = if (foodItem.id == 0L) {
            foodRepository.saveFoodItem(foodItem)
        } else {
            foodItem.id
        }
        val log = FoodLog(
            foodItem = foodItem.copy(id = itemId),
            massGrams = massGrams,
            dateEpochDay = dateEpochDay,
            mealType = mealType,
        )
        return foodLogRepository.addLog(log)
    }
}

class GetDailyLogsUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository
) {
    operator fun invoke(dateEpochDay: Long): Flow<List<FoodLog>> =
        foodLogRepository.getLogsForDay(dateEpochDay)
}

class DeleteLogUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository
) {
    suspend operator fun invoke(logId: Long) =
        foodLogRepository.deleteLog(logId)
}

class GetNutritionStatsUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository
) {
    /** Returns per-day nutrition summaries for the given range */
    operator fun invoke(startEpochDay: Long, endEpochDay: Long): Flow<List<DayNutrition>> =
        foodLogRepository.getLogsForRange(startEpochDay, endEpochDay).map { logs ->
            logs
                .groupBy { it.dateEpochDay }
                .map { (day, dayLogs) ->
                    DayNutrition(
                        dateEpochDay = day,
                        calories = dayLogs.sumOf { it.calories },
                        protein = dayLogs.sumOf { it.protein },
                        fat = dayLogs.sumOf { it.fat },
                        saturatedFat = dayLogs.sumOf { it.saturatedFat },
                        carbohydrates = dayLogs.sumOf { it.carbohydrates },
                        sugars = dayLogs.sumOf { it.sugars },
                        fiber = dayLogs.sumOf { it.fiber },
                        sodium = dayLogs.sumOf { it.sodium },
                        logCount = dayLogs.size,
                    )
                }
                .sortedBy { it.dateEpochDay }
        }
}
