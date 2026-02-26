package com.nutritrack.data.local.dao

import androidx.room.*
import com.nutritrack.data.local.entity.FoodItemEntity
import com.nutritrack.data.local.entity.FoodLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodItemEntity): Long

    @Query("SELECT * FROM food_items WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' LIMIT 50")
    suspend fun searchByName(query: String): List<FoodItemEntity>

    @Query("SELECT * FROM food_items WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): FoodItemEntity?

    @Query("SELECT * FROM food_items WHERE id = :id")
    suspend fun findById(id: Long): FoodItemEntity?
}

@Dao
interface FoodLogDao {
    @Insert
    suspend fun insert(log: FoodLogEntity): Long

    @Delete
    suspend fun delete(log: FoodLogEntity)

    @Query("DELETE FROM food_logs WHERE id = :logId")
    suspend fun deleteById(logId: Long)

    @Query("UPDATE food_logs SET massGrams = :massGrams WHERE id = :logId")
    suspend fun updateMass(logId: Long, massGrams: Double)

    @Query("""
        SELECT fl.*, fi.id as fi_id, fi.barcode, fi.name, fi.brand,
               fi.caloriesPer100g, fi.proteinPer100g, fi.fatPer100g,
               fi.saturatedFatPer100g, fi.carbohydratesPer100g,
               fi.sugarsPer100g, fi.fiberPer100g, fi.sodiumPer100g
        FROM food_logs fl
        INNER JOIN food_items fi ON fl.foodItemId = fi.id
        WHERE fl.dateEpochDay = :dateEpochDay
        ORDER BY fl.loggedAtMs ASC
    """)
    fun observeLogsForDay(dateEpochDay: Long): Flow<List<FoodLogWithItem>>

    @Query("""
        SELECT fl.*, fi.id as fi_id, fi.barcode, fi.name, fi.brand,
               fi.caloriesPer100g, fi.proteinPer100g, fi.fatPer100g,
               fi.saturatedFatPer100g, fi.carbohydratesPer100g,
               fi.sugarsPer100g, fi.fiberPer100g, fi.sodiumPer100g
        FROM food_logs fl
        INNER JOIN food_items fi ON fl.foodItemId = fi.id
        WHERE fl.dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY fl.dateEpochDay ASC, fl.loggedAtMs ASC
    """)
    fun observeLogsForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<FoodLogWithItem>>
}

data class FoodLogWithItem(
    // food_logs columns
    val id: Long,
    val foodItemId: Long,
    val massGrams: Double,
    val dateEpochDay: Long,
    val mealType: String,
    val loggedAtMs: Long,
    // food_items columns (aliased)
    val fi_id: Long,
    val barcode: String?,
    val name: String,
    val brand: String?,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val saturatedFatPer100g: Double,
    val carbohydratesPer100g: Double,
    val sugarsPer100g: Double,
    val fiberPer100g: Double,
    val sodiumPer100g: Double,
)
