package com.nutritrack.presentation

import app.cash.turbine.test
import com.nutritrack.MainDispatcherRule
import com.nutritrack.TestFixtures
import com.nutritrack.domain.usecase.LogFoodUseCase
import com.nutritrack.domain.usecase.SearchFoodUseCase
import com.nutritrack.presentation.search.SearchViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var searchFoodUseCase: SearchFoodUseCase
    private lateinit var logFoodUseCase: LogFoodUseCase
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        searchFoodUseCase = mockk()
        logFoodUseCase = mockk(relaxed = true)
        viewModel = SearchViewModel(searchFoodUseCase, logFoodUseCase)
    }

    @Test
    fun `initial state is empty`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.query.isEmpty())
            assertTrue(state.results.isEmpty())
            assertFalse(state.isSearching)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `query update triggers debounced search`() = runTest {
        coEvery { searchFoodUseCase("apple") } returns listOf(TestFixtures.apple)

        viewModel.onQueryChange("apple")

        // Before debounce delay completes
        viewModel.uiState.test {
            val searchingState = awaitItem()
            assertTrue(searchingState.isSearching || searchingState.query == "apple")
            cancelAndIgnoreRemainingEvents()
        }

        // After debounce
        advanceTimeBy(500)
        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val finalState = awaitItem()
            assertEquals(1, finalState.results.size)
            assertEquals("Apple", finalState.results[0].name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearing query empties results immediately`() = runTest {
        coEvery { searchFoodUseCase(any()) } returns listOf(TestFixtures.apple)

        viewModel.onQueryChange("apple")
        advanceTimeBy(500)
        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onQueryChange("")

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.results.isEmpty())
            assertFalse(state.isSearching)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selecting a food sets it as selectedFood`() = runTest {
        viewModel.onFoodSelected(TestFixtures.apple)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(TestFixtures.apple, state.selectedFood)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updating mass updates massGrams state`() = runTest {
        viewModel.onMassChange("250")

        viewModel.uiState.test {
            assertEquals("250", awaitItem().massGrams)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `logFood with invalid mass sets error`() = runTest {
        viewModel.onFoodSelected(TestFixtures.apple)
        viewModel.onMassChange("abc")
        viewModel.onLogFood()

        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.error != null)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
