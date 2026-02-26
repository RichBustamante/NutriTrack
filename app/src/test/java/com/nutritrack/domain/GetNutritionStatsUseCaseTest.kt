package com.nutritrack.domain

import app.cash.turbine.test
import com.nutritrack.TestFixtures
import com.nutritrack.domain.model.FoodLog
import com.nutritrack.domain.repository.FoodLogRepository
import com.nutritrack.domain.usecase.GetNutritionStatsUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class GetNutritionStatsUseCaseTest {

    private lateinit var repository: FoodLogRepository
    private lateinit var useCase: GetNutritionStatsUseCase

    private val startDay = TestFixtures.today.minusDays(6).toEpochDay()
    private val endDay   = TestFixtures.today.toEpochDay()

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetNutritionStatsUseCase(repository)
    }

    @Test
    fun `emits empty list when repository returns no logs`() = runTest {
        every { repository.getLogsForRange(startDay, endDay) } returns flowOf(emptyList())

        useCase(startDay, endDay).test {
            val result = awaitItem()
            assertEquals(0, result.size)
            awaitComplete()
        }
    }

    @Test
    fun `aggregates multiple logs on the same day`() = runTest {
        val logs: List<FoodLog> = listOf(
            TestFixtures.appleLog(massGrams = 100.0),   // 52 kcal
            TestFixtures.chickenLog(massGrams = 100.0), // 165 kcal
        )
        every { repository.getLogsForRange(startDay, endDay) } returns flowOf(logs)

        useCase(startDay, endDay).test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals(217.0, result[0].calories, 0.5)
            assertEquals(2, result[0].logCount)
            awaitComplete()
        }
    }

    @Test
    fun `separates logs across different days`() = runTest {
        val yesterday = TestFixtures.today.minusDays(1)
        val logToday     = TestFixtures.appleLog().copy(dateEpochDay = TestFixtures.today.toEpochDay())
        val logYesterday = TestFixtures.chickenLog().copy(dateEpochDay = yesterday.toEpochDay())

        every { repository.getLogsForRange(startDay, endDay) } returns flowOf(listOf(logToday, logYesterday))

        useCase(startDay, endDay).test {
            val result = awaitItem()
            assertEquals(2, result.size)
            // Results are sorted by date ascending
            assertEquals(yesterday.toEpochDay(), result[0].dateEpochDay)
            assertEquals(TestFixtures.today.toEpochDay(), result[1].dateEpochDay)
            awaitComplete()
        }
    }

    @Test
    fun `correctly sums protein across all logs for a day`() = runTest {
        val logs = listOf(
            TestFixtures.chickenLog(massGrams = 100.0), // 31g protein
            TestFixtures.chickenLog(massGrams = 100.0), // 31g protein
        )
        every { repository.getLogsForRange(startDay, endDay) } returns flowOf(logs)

        useCase(startDay, endDay).test {
            val result = awaitItem()
            assertEquals(62.0, result[0].protein, 0.1)
            awaitComplete()
        }
    }
}
