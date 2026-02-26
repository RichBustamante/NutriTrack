package com.nutritrack.domain.repository

import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.FoodLog
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    /** Search cached food items by name */
    suspend fun searchFoodByName(query: String): List<FoodItem>

    /** Look up a food item by barcode (checks local cache first, then remote API) */
    suspend fun getFoodByBarcode(barcode: String): FoodItem?

    /** Persist a new food item to local cache */
    suspend fun saveFoodItem(foodItem: FoodItem): Long
}

interface FoodLogRepository {
    /** Observe all log entries for a given epoch day */
    fun getLogsForDay(dateEpochDay: Long): Flow<List<FoodLog>>

    /** Observe all log entries within an inclusive date range */
    fun getLogsForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<FoodLog>>

    /** Add a new log entry */
    suspend fun addLog(foodLog: FoodLog): Long

    /** Delete a log entry by id */
    suspend fun deleteLog(logId: Long)

    /** Update mass of an existing log */
    suspend fun updateLogMass(logId: Long, newMassGrams: Double)
}
