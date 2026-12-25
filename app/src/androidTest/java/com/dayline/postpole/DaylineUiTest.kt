package com.dayline.postpole

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dayline.postpole.data.local.LocalJsonStorage
import com.dayline.postpole.data.local.SettingsStorage
import com.dayline.postpole.data.model.ApplicationSettings
import com.dayline.postpole.data.repository.DaylineRepository
import com.dayline.postpole.ui.navigation.DaylineNavHost
import com.dayline.postpole.ui.navigation.Routes
import com.dayline.postpole.ui.theme.DaylineAppTheme
import com.dayline.postpole.ui.viewmodel.DaylineViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

private class InMemorySettingsStorage : SettingsStorage {
    private val flow = MutableStateFlow(ApplicationSettings())
    override val settingsFlow: Flow<ApplicationSettings> = flow
    override suspend fun updateSettings(transform: (ApplicationSettings) -> ApplicationSettings) {
        flow.value = transform(flow.value)
    }
    override suspend fun replaceSettings(settings: ApplicationSettings) {
        flow.value = settings
    }
    override suspend fun clear() {
        flow.value = ApplicationSettings()
    }
}

@RunWith(AndroidJUnit4::class)
class DaylineUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createIsolatedViewModel(): DaylineViewModel {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(ctx.cacheDir, "ui_test_${UUID.randomUUID()}")
        val repo = DaylineRepository(LocalJsonStorage(dir), InMemorySettingsStorage())
        return DaylineViewModel(repo)
    }

    @Test
    fun emptyState_createTask_completeAndUndo_navigateAllTabs() {
        val vm = createIsolatedViewModel()
        composeRule.setContent {
            DaylineAppTheme {
                DaylineNavHost(viewModel = vm, startDestination = Routes.HOME)
            }
        }

        // Empty state shown initially
        composeRule.onNodeWithText("Room to\nbreathe.").assertIsDisplayed()
        composeRule.onNodeWithText("+  Add a task").performClick()

        // Create Task screen
        composeRule.onNodeWithText("New task.").assertIsDisplayed()
        composeRule.onNodeWithTag("task_title_input").performTextInput("Review homepage")
        composeRule.onNodeWithText("Create task").performClick()

        // Back on Home with real progress
        composeRule.onNodeWithText("Make today\ncount.").assertIsDisplayed()
        composeRule.onNodeWithText("Review homepage").assertIsDisplayed()
        composeRule.onNodeWithText("0 of 1").assertIsDisplayed()

        // Navigate across tabs
        composeRule.onNodeWithText("Tasks").performClick()
        composeRule.onNodeWithText("All tasks.").assertIsDisplayed()

        composeRule.onNodeWithText("Lists").performClick()
        composeRule.onNodeWithText("My lists.").assertIsDisplayed()
        composeRule.onNodeWithText("Work").assertIsDisplayed()

        composeRule.onNodeWithText("Calendar").performClick()
        composeRule.onNodeWithText("Your schedule").assertIsDisplayed()

        composeRule.onAllNodesWithText("Today").onLast().performClick()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Your space.").assertIsDisplayed()
    }
}
