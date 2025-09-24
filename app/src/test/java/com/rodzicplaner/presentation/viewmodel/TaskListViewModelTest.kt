package com.rodzicplaner.presentation.viewmodel

import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.domain.usecase.TaskUseCase
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.util.*

@RunWith(MockitoJUnitRunner::class)
class TaskListViewModelTest {

    @Mock
    private lateinit var taskUseCase: TaskUseCase

    private lateinit var taskListViewModel: TaskListViewModel

    @Before
    fun setup() {
        taskListViewModel = TaskListViewModel(taskUseCase)
    }

    @Test
    fun `initial state has correct default values`() = runTest {
        // Given
        val initialState = taskListViewModel.uiState.value

        // Then
        assert(initialState.tasks.isEmpty())
        assert(initialState.selectedFilter == "all")
        assert(!initialState.isLoading)
        assert(initialState.error == null)
    }

    @Test
    fun `setFilter updates selected filter and reloads tasks`() = runTest {
        // Given
        val tasks = listOf(createTestTask("1", "Task 1"))
        whenever(taskUseCase.getAllTasks()).thenReturn(flowOf(tasks))

        // When
        taskListViewModel.setFilter("pending")

        // Then
        val state = taskListViewModel.uiState.value
        assert(state.selectedFilter == "pending")
        verify(taskUseCase).getAllTasks()
    }

    @Test
    fun `toggleTaskCompletion calls use case and reloads tasks`() = runTest {
        // Given
        val taskId = "1"
        val tasks = listOf(createTestTask("1", "Task 1"))
        whenever(taskUseCase.getAllTasks()).thenReturn(flowOf(tasks))

        // When
        taskListViewModel.toggleTaskCompletion(taskId)

        // Then
        verify(taskUseCase).toggleTaskCompletion(taskId)
        verify(taskUseCase, atLeastOnce()).getAllTasks()
    }

    @Test
    fun `deleteTask calls use case and reloads tasks`() = runTest {
        // Given
        val taskId = "1"
        val tasks = listOf(createTestTask("1", "Task 1"))
        whenever(taskUseCase.getAllTasks()).thenReturn(flowOf(tasks))

        // When
        taskListViewModel.deleteTask(taskId)

        // Then
        verify(taskUseCase).deleteTask(taskId)
        verify(taskUseCase, atLeastOnce()).getAllTasks()
    }

    @Test
    fun `clearError removes error from state`() = runTest {
        // Given
        // Simulate error state by calling a method that might fail
        whenever(taskUseCase.toggleTaskCompletion(any())).thenThrow(RuntimeException("Test error"))

        // When
        taskListViewModel.toggleTaskCompletion("1")
        taskListViewModel.clearError()

        // Then
        val state = taskListViewModel.uiState.value
        assert(state.error == null)
    }

    @Test
    fun `error is set when toggleTaskCompletion fails`() = runTest {
        // Given
        val taskId = "1"
        val errorMessage = "Test error"
        whenever(taskUseCase.toggleTaskCompletion(taskId)).thenThrow(RuntimeException(errorMessage))

        // When
        taskListViewModel.toggleTaskCompletion(taskId)

        // Then
        val state = taskListViewModel.uiState.value
        assert(state.error != null)
        assert(state.error!!.contains(errorMessage))
    }

    @Test
    fun `error is set when deleteTask fails`() = runTest {
        // Given
        val taskId = "1"
        val errorMessage = "Test error"
        whenever(taskUseCase.deleteTask(taskId)).thenThrow(RuntimeException(errorMessage))

        // When
        taskListViewModel.deleteTask(taskId)

        // Then
        val state = taskListViewModel.uiState.value
        assert(state.error != null)
        assert(state.error!!.contains(errorMessage))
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
