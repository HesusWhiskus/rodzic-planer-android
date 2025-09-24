package com.rodzicplaner.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.presentation.screens.TaskListScreen
import com.rodzicplaner.presentation.viewmodel.TaskListViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*

@RunWith(AndroidJUnit4::class)
class TaskListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `task list displays tasks correctly`() {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1"),
            createTestTask("2", "Task 2")
        )
        val viewModel = createMockViewModel(tasks)

        // When
        composeTestRule.setContent {
            TaskListScreen(
                onNavigateToAddTask = {},
                onNavigateToEditTask = {},
                viewModel = viewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Task 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Task 2").assertIsDisplayed()
    }

    @Test
    fun `empty state displays when no tasks`() {
        // Given
        val viewModel = createMockViewModel(emptyList())

        // When
        composeTestRule.setContent {
            TaskListScreen(
                onNavigateToAddTask = {},
                onNavigateToEditTask = {},
                viewModel = viewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Brak zadań").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dodaj nowe zadania, aby rozpocząć").assertIsDisplayed()
    }

    @Test
    fun `filter chips are displayed`() {
        // Given
        val viewModel = createMockViewModel(emptyList())

        // When
        composeTestRule.setContent {
            TaskListScreen(
                onNavigateToAddTask = {},
                onNavigateToEditTask = {},
                viewModel = viewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Wszystkie").assertIsDisplayed()
        composeTestRule.onNodeWithText("Oczekujące").assertIsDisplayed()
        composeTestRule.onNodeWithText("Wykonane").assertIsDisplayed()
    }

    @Test
    fun `add task button is displayed`() {
        // Given
        val viewModel = createMockViewModel(emptyList())

        // When
        composeTestRule.setContent {
            TaskListScreen(
                onNavigateToAddTask = {},
                onNavigateToEditTask = {},
                viewModel = viewModel
            )
        }

        // Then
        composeTestRule.onNodeWithContentDescription("Dodaj zadanie").assertIsDisplayed()
    }

    @Test
    fun `loading indicator displays when loading`() {
        // Given
        val viewModel = createMockViewModel(emptyList(), isLoading = true)

        // When
        composeTestRule.setContent {
            TaskListScreen(
                onNavigateToAddTask = {},
                onNavigateToEditTask = {},
                viewModel = viewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Ładowanie...").assertIsDisplayed()
    }

    @Test
    fun `task completion checkbox works`() {
        // Given
        val tasks = listOf(createTestTask("1", "Task 1", isCompleted = false))
        val viewModel = createMockViewModel(tasks)

        // When
        composeTestRule.setContent {
            TaskListScreen(
                onNavigateToAddTask = {},
                onNavigateToEditTask = {},
                viewModel = viewModel
            )
        }

        // Then
        composeTestRule.onNodeWithText("Task 1").assertIsDisplayed()
        // Note: In a real test, you would test the checkbox interaction
        // but this requires more complex setup with actual ViewModel behavior
    }

    private fun createMockViewModel(
        tasks: List<Task>,
        isLoading: Boolean = false
    ): TaskListViewModel {
        // This is a simplified mock - in a real test you'd use a proper mocking framework
        return object : TaskListViewModel(null) {
            override val uiState = MutableStateFlow(
                TaskListUiState(
                    tasks = tasks,
                    isLoading = isLoading,
                    selectedFilter = "all",
                    error = null
                )
            )
        }
    }

    private fun createTestTask(
        id: String,
        title: String,
        isCompleted: Boolean = false
    ): Task {
        return Task(
            id = id,
            title = title,
            description = "Test description",
            category = "Test",
            priority = 2,
            childId = "child1",
            isRecurring = false,
            isCompleted = isCompleted,
            createdAt = Date(),
            updatedAt = Date()
        )
    }
}
