package com.nutritrack.presentation

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nutritrack.TestFixtures
import com.nutritrack.domain.usecase.DeleteLogUseCase
import com.nutritrack.domain.usecase.GetDailyLogsUseCase
import com.nutritrack.presentation.log.LogScreen
import com.nutritrack.presentation.log.LogViewModel
import com.nutritrack.presentation.theme.NutriTrackTheme
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LogScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var getDailyLogsUseCase: GetDailyLogsUseCase
    private lateinit var deleteLogUseCase: DeleteLogUseCase

    @Before
    fun setUp() {
        getDailyLogsUseCase = mockk()
        deleteLogUseCase = mockk(relaxed = true)
    }

    private fun setContent(viewModel: LogViewModel) {
        composeTestRule.setContent {
            NutriTrackTheme {
                LogScreen(
                    onNavigateToSearch = {},
                    onNavigateToScanner = {},
                    viewModel = viewModel,
                )
            }
        }
    }

    @Test
    fun emptyStateShowsPlaceholderText() {
        every { getDailyLogsUseCase(any()) } returns flowOf(emptyList())
        val vm = LogViewModel(getDailyLogsUseCase, deleteLogUseCase)
        setContent(vm)

        composeTestRule.onNodeWithText("No food logged yet").assertIsDisplayed()
    }

    @Test
    fun loggedFoodItemIsDisplayed() {
        every { getDailyLogsUseCase(any()) } returns flowOf(listOf(TestFixtures.appleLog()))
        val vm = LogViewModel(getDailyLogsUseCase, deleteLogUseCase)
        setContent(vm)

        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
    }

    @Test
    fun logScreenShowsTodayLabel() {
        every { getDailyLogsUseCase(any()) } returns flowOf(emptyList())
        val vm = LogViewModel(getDailyLogsUseCase, deleteLogUseCase)
        setContent(vm)

        composeTestRule.onNodeWithText("Today").assertIsDisplayed()
    }

    @Test
    fun macroTotalsAreDisplayedForLogs() {
        every { getDailyLogsUseCase(any()) } returns flowOf(listOf(TestFixtures.appleLog(150.0)))
        val vm = LogViewModel(getDailyLogsUseCase, deleteLogUseCase)
        setContent(vm)

        // 52 kcal/100g × 150g = 78 kcal → should show "78" somewhere in the macro card
        composeTestRule.onAllNodesWithText("78", substring = true).fetchSemanticsNodes().let {
            assert(it.isNotEmpty()) { "Expected calories ~78 to appear on screen" }
        }
    }

    @Test
    fun brandNameIsDisplayedWhenPresent() {
        every { getDailyLogsUseCase(any()) } returns flowOf(listOf(TestFixtures.appleLog()))
        val vm = LogViewModel(getDailyLogsUseCase, deleteLogUseCase)
        setContent(vm)

        composeTestRule.onNodeWithText("Generic").assertIsDisplayed()
    }
}
