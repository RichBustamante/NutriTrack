package com.nutritrack.presentation

import app.cash.turbine.test
import com.nutritrack.MainDispatcherRule
import com.nutritrack.TestFixtures
import com.nutritrack.domain.usecase.DeleteLogUseCase
import com.nutritrack.domain.usecase.GetDailyLogsUseCase
import com.nutritrack.presentation.log.LogViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class LogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getDailyLogsUseCase: GetDailyLogsUseCase
    private lateinit var deleteLogUseCase: DeleteLogUseCase
    private lateinit var viewModel: LogViewModel

    @Before
    fun setUp() {
        getDailyLogsUseCase = mockk()
        deleteLogUseCase = mockk(relaxed = true)

        // Default: return empty list for any date
        every { getDailyLogsUseCase(any()) } returns flowOf(emptyList())
    }

    private fun createViewModel(): LogViewModel =
        LogViewModel(getDailyLogsUseCase, deleteLogUseCase)

    @Test
    fun `initial state has today as selected date`() = runTest {
        viewModel = createViewModel()
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(LocalDate.now(), state.selectedDate)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `changing date updates selectedDate in state`() = runTest {
        viewModel = createViewModel()
        val newDate = LocalDate.of(2025, 1, 1)
        viewModel.onDateChanged(newDate)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(newDate, state.selectedDate)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `logs from use case are reflected in state`() = runTest {
        val logs = listOf(TestFixtures.appleLog(), TestFixtures.chickenLog())
        every { getDailyLogsUseCase(any()) } returns flowOf(logs)

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(2, state.logs.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `total calories sums all log entries`() = runTest {
        // Apple 150g → 78 kcal, Chicken 200g → 330 kcal → total ~408 kcal
        val logs = listOf(
            TestFixtures.appleLog(massGrams = 150.0),
            TestFixtures.chickenLog(massGrams = 200.0),
        )
        every { getDailyLogsUseCase(any()) } returns flowOf(logs)

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(408.0, state.totalCalories, 1.0)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleting a log calls use case with correct id`() = runTest {
        viewModel = createViewModel()
        viewModel.onDeleteLog(42L)
        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        coVerify { deleteLogUseCase(42L) }
    }
}
