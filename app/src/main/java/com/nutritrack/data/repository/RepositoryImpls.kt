package com.nutritrack.data.repository

import com.nutritrack.data.local.dao.FoodItemDao
import com.nutritrack.data.local.dao.FoodLogDao
import com.nutritrack.data.local.entity.toDomain
import com.nutritrack.data.local.entity.toEntity
import com.nutritrack.data.remote.api.OpenFoodFactsService
import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.FoodLog
import com.nutritrack.domain.repository.FoodLogRepository
import com.nutritrack.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodRepositoryImpl @Inject constructor(
    private val foodItemDao: FoodItemDao,
    private val openFoodFactsService: OpenFoodFactsService,
) : FoodRepository {

    override suspend fun searchFoodByName(query: String): List<FoodItem> {
        // Search local cache first
        val local = foodItemDao.searchByName(query).map { it.toDomain() }
        if (local.isNotEmpty()) return local

        // Fall back to remote API
        return try {
            openFoodFactsService.searchProducts(query).products
                .filter { !it.name.isNullOrBlank() }
                .map { it.toDomain() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getFoodByBarcode(barcode: String): FoodItem? {
        // Check local cache
        foodItemDao.findByBarcode(barcode)?.let { return it.toDomain() }

        // Fetch from remote
        return try {
            val response = openFoodFactsService.getProductByBarcode(barcode)
            if (response.status == 1) {
                response.product?.toDomain()
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveFoodItem(foodItem: FoodItem): Long =
        foodItemDao.insert(foodItem.toEntity())
}

@Singleton
class FoodLogRepositoryImpl @Inject constructor(
    private val foodLogDao: FoodLogDao,
) : FoodLogRepository {

    override fun getLogsForDay(dateEpochDay: Long): Flow<List<FoodLog>> =
        foodLogDao.observeLogsForDay(dateEpochDay).map { list -> list.map { it.toDomain() } }

    override fun getLogsForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<FoodLog>> =
        foodLogDao.observeLogsForRange(startEpochDay, endEpochDay).map { list -> list.map { it.toDomain() } }

    override suspend fun addLog(foodLog: FoodLog): Long {
        val entity = com.nutritrack.data.local.entity.FoodLogEntity(
            foodItemId = foodLog.foodItem.id,
            massGrams = foodLog.massGrams,
            dateEpochDay = foodLog.dateEpochDay,
            mealType = foodLog.mealType.name,
            loggedAtMs = foodLog.loggedAtMs,
        )
        return foodLogDao.insert(entity)
    }

    override suspend fun deleteLog(logId: Long) = foodLogDao.deleteById(logId)

    override suspend fun updateLogMass(logId: Long, newMassGrams: Double) =
        foodLogDao.updateMass(logId, newMassGrams)
}
