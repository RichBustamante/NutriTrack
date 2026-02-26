package com.nutritrack.presentation

import app.cash.turbine.test
import com.nutritrack.MainDispatcherRule
import com.nutritrack.TestFixtures
import com.nutritrack.domain.model.DayNutrition
import com.nutritrack.domain.usecase.GetNutritionStatsUseCase
import com.nutritrack.presentation.stats.StatsRange
import com.nutritrack.presentation.stats.StatsViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class StatsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getNutritionStatsUseCase: GetNutritionStatsUseCase
    private lateinit var viewModel: StatsViewModel

    @Before
    fun setUp() {
        getNutritionStatsUseCase = mockk()
        every { getNutritionStatsUseCase(any(), any()) } returns flowOf(emptyList())
    }

    @Test
    fun `default range is WEEK`() = runTest {
        viewModel = StatsViewModel(getNutritionStatsUseCase)
        viewModel.uiState.test {
            assertEquals(StatsRange.WEEK, awaitItem().range)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `changing range updates state`() = runTest {
        viewModel = StatsViewModel(getNutritionStatsUseCase)
        viewModel.onRangeChange(StatsRange.MONTH)

        viewModel.uiState.test {
            assertEquals(StatsRange.MONTH, awaitItem().range)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `average calories computed correctly`() = runTest {
        val dayStats = listOf(
            DayNutrition(dateEpochDay = TestFixtures.today.toEpochDay(),              calories = 2000.0),
            DayNutrition(dateEpochDay = TestFixtures.today.minusDays(1).toEpochDay(), calories = 1500.0),
        )
        every { getNutritionStatsUseCase(any(), any()) } returns flowOf(dayStats)

        viewModel = StatsViewModel(getNutritionStatsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1750.0, state.avgCalories, 1.0)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty stats results in zero averages`() = runTest {
        every { getNutritionStatsUseCase(any(), any()) } returns flowOf(emptyList())
        viewModel = StatsViewModel(getNutritionStatsUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(0.0, state.avgCalories, 0.001)
            assertEquals(0.0, state.avgProtein, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
