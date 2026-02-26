package com.nutritrack.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nutritrack.data.local.NutriTrackDatabase
import com.nutritrack.data.local.dao.FoodItemDao
import com.nutritrack.data.local.dao.FoodLogDao
import com.nutritrack.data.local.entity.FoodItemEntity
import com.nutritrack.data.local.entity.FoodLogEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NutriTrackDatabaseTest {

    private lateinit var db: NutriTrackDatabase
    private lateinit var foodItemDao: FoodItemDao
    private lateinit var foodLogDao: FoodLogDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NutriTrackDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        foodItemDao = db.foodItemDao()
        foodLogDao  = db.foodLogDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    // ── FoodItem ──────────────────────────────────────────────────────────────

    @Test
    fun insertAndRetrieveFoodItemByBarcode() = runTest {
        val entity = sampleFoodEntity()
        foodItemDao.insert(entity)

        val retrieved = foodItemDao.findByBarcode("0001234567890")
        assertNotNull(retrieved)
        assertEquals("Test Food", retrieved!!.name)
    }

    @Test
    fun searchFoodByNameReturnsMatchingItems() = runTest {
        foodItemDao.insert(sampleFoodEntity(name = "Banana Bread"))
        foodItemDao.insert(sampleFoodEntity(name = "Apple Juice", barcode = "1111111111111"))

        val results = foodItemDao.searchByName("Banana")
        assertEquals(1, results.size)
        assertEquals("Banana Bread", results[0].name)
    }

    @Test
    fun findByBarcodeReturnsNullWhenNotFound() = runTest {
        val result = foodItemDao.findByBarcode("9999999999999")
        assertNull(result)
    }

    // ── FoodLog ───────────────────────────────────────────────────────────────

    @Test
    fun insertLogAndObserveForDay() = runTest {
        val itemId = foodItemDao.insert(sampleFoodEntity())
        val log = FoodLogEntity(
            foodItemId = itemId,
            massGrams = 150.0,
            dateEpochDay = 20000L,
            mealType = "BREAKFAST",
            loggedAtMs = System.currentTimeMillis(),
        )
        foodLogDao.insert(log)

        val logs = foodLogDao.observeLogsForDay(20000L).first()
        assertEquals(1, logs.size)
        assertEquals(150.0, logs[0].massGrams, 0.001)
        assertEquals("Test Food", logs[0].name)
    }

    @Test
    fun deleteLogRemovesItFromObservation() = runTest {
        val itemId = foodItemDao.insert(sampleFoodEntity())
        val logId  = foodLogDao.insert(
            FoodLogEntity(foodItemId = itemId, massGrams = 100.0,
                dateEpochDay = 20001L, mealType = "LUNCH",
                loggedAtMs = System.currentTimeMillis())
        )

        foodLogDao.deleteById(logId)

        val logs = foodLogDao.observeLogsForDay(20001L).first()
        assertEquals(0, logs.size)
    }

    @Test
    fun observeLogsForRangeReturnsCorrectDays() = runTest {
        val itemId = foodItemDao.insert(sampleFoodEntity())
        // Insert logs on days 100, 101, 102, 105
        listOf(100L, 101L, 102L, 105L).forEach { day ->
            foodLogDao.insert(
                FoodLogEntity(foodItemId = itemId, massGrams = 50.0,
                    dateEpochDay = day, mealType = "DINNER",
                    loggedAtMs = System.currentTimeMillis())
            )
        }

        val logs = foodLogDao.observeLogsForRange(startEpochDay = 100L, endEpochDay = 102L).first()
        assertEquals(3, logs.size)
    }

    @Test
    fun updateMassChangesStoredValue() = runTest {
        val itemId = foodItemDao.insert(sampleFoodEntity())
        val logId  = foodLogDao.insert(
            FoodLogEntity(foodItemId = itemId, massGrams = 100.0,
                dateEpochDay = 20002L, mealType = "SNACK",
                loggedAtMs = System.currentTimeMillis())
        )

        foodLogDao.updateMass(logId, 250.0)

        val logs = foodLogDao.observeLogsForDay(20002L).first()
        assertEquals(250.0, logs[0].massGrams, 0.001)
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun sampleFoodEntity(
        name: String = "Test Food",
        barcode: String = "0001234567890",
    ) = FoodItemEntity(
        barcode = barcode,
        name = name,
        brand = "Test Brand",
        caloriesPer100g = 100.0,
        proteinPer100g = 10.0,
        fatPer100g = 5.0,
        saturatedFatPer100g = 1.0,
        carbohydratesPer100g = 20.0,
        sugarsPer100g = 5.0,
        fiberPer100g = 2.0,
        sodiumPer100g = 0.01,
    )
}
