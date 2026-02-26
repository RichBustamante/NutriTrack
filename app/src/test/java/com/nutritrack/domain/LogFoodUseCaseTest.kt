package com.nutritrack.domain

import com.nutritrack.TestFixtures
import com.nutritrack.domain.model.MealType
import com.nutritrack.domain.repository.FoodLogRepository
import com.nutritrack.domain.repository.FoodRepository
import com.nutritrack.domain.usecase.LogFoodUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LogFoodUseCaseTest {

    private lateinit var foodRepo: FoodRepository
    private lateinit var logRepo: FoodLogRepository
    private lateinit var useCase: LogFoodUseCase

    @Before
    fun setUp() {
        foodRepo = mockk()
        logRepo = mockk()
        useCase = LogFoodUseCase(logRepo, foodRepo)
    }

    @Test
    fun `persists food item when id is 0`() = runTest {
        val newFood = TestFixtures.apple.copy(id = 0L)
        coEvery { foodRepo.saveFoodItem(any()) } returns 99L
        coEvery { logRepo.addLog(any()) } returns 1L

        useCase(newFood, 100.0, TestFixtures.today.toEpochDay())

        coVerify(exactly = 1) { foodRepo.saveFoodItem(newFood) }
    }

    @Test
    fun `does not re-save food item when id is non-zero`() = runTest {
        val existingFood = TestFixtures.apple // id = 1
        coEvery { logRepo.addLog(any()) } returns 1L

        useCase(existingFood, 100.0, TestFixtures.today.toEpochDay())

        coVerify(exactly = 0) { foodRepo.saveFoodItem(any()) }
    }

    @Test
    fun `log entry uses provided mass and meal type`() = runTest {
        val logSlot = slot<com.nutritrack.domain.model.FoodLog>()
        coEvery { logRepo.addLog(capture(logSlot)) } returns 1L

        useCase(
            foodItem = TestFixtures.chickenBreast,
            massGrams = 250.0,
            dateEpochDay = TestFixtures.today.toEpochDay(),
            mealType = MealType.DINNER
        )

        assertEquals(250.0, logSlot.captured.massGrams, 0.001)
        assertEquals(MealType.DINNER, logSlot.captured.mealType)
    }

    @Test
    fun `log entry has correct date`() = runTest {
        val logSlot = slot<com.nutritrack.domain.model.FoodLog>()
        coEvery { logRepo.addLog(capture(logSlot)) } returns 1L

        val date = TestFixtures.today.toEpochDay()
        useCase(TestFixtures.apple, 100.0, date)

        assertEquals(date, logSlot.captured.dateEpochDay)
    }
}
