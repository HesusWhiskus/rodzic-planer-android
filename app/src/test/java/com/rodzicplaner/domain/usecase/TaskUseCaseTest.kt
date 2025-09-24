package com.rodzicplaner.domain.usecase

import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.data.repository.TaskRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.util.*

@RunWith(MockitoJUnitRunner::class)
class TaskUseCaseTest {

    @Mock
    private lateinit var taskRepository: TaskRepository

    private lateinit var taskUseCase: TaskUseCase

    @Before
    fun setup() {
        taskUseCase = TaskUseCase(taskRepository)
    }

    @Test
    fun `getAllTasks returns all tasks from repository`() = runTest {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1"),
            createTestTask("2", "Task 2")
        )
        whenever(taskRepository.getAllTasks()).thenReturn(flowOf(tasks))

        // When
        val result = taskUseCase.getAllTasks().first()

        // Then
        assert(result.size == 2)
        verify(taskRepository).getAllTasks()
    }

    @Test
    fun `getTasksByChild returns tasks for specific child`() = runTest {
        // Given
        val childId = "child1"
        val tasks = listOf(createTestTask("1", "Task 1", childId))
        whenever(taskRepository.getTasksByChild(childId)).thenReturn(flowOf(tasks))

        // When
        val result = taskUseCase.getTasksByChild(childId).first()

        // Then
        assert(result.size == 1)
        assert(result.first().childId == childId)
        verify(taskRepository).getTasksByChild(childId)
    }

    @Test
    fun `getTaskById returns task when exists`() = runTest {
        // Given
        val taskId = "1"
        val task = createTestTask(taskId, "Task 1")
        whenever(taskRepository.getTaskById(taskId)).thenReturn(task)

        // When
        val result = taskUseCase.getTaskById(taskId)

        // Then
        assert(result == task)
        verify(taskRepository).getTaskById(taskId)
    }

    @Test
    fun `getTaskById returns null when not exists`() = runTest {
        // Given
        val taskId = "nonexistent"
        whenever(taskRepository.getTaskById(taskId)).thenReturn(null)

        // When
        val result = taskUseCase.getTaskById(taskId)

        // Then
        assert(result == null)
        verify(taskRepository).getTaskById(taskId)
    }

    @Test
    fun `getPendingTasks returns only pending tasks`() = runTest {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1", isCompleted = false),
            createTestTask("2", "Task 2", isCompleted = true)
        )
        whenever(taskRepository.getPendingTasks()).thenReturn(flowOf(tasks.filter { !it.isCompleted }))

        // When
        val result = taskUseCase.getPendingTasks().first()

        // Then
        assert(result.size == 1)
        assert(result.first().isCompleted == false)
        verify(taskRepository).getPendingTasks()
    }

    @Test
    fun `getCompletedTasks returns only completed tasks`() = runTest {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1", isCompleted = false),
            createTestTask("2", "Task 2", isCompleted = true)
        )
        whenever(taskRepository.getCompletedTasks()).thenReturn(flowOf(tasks.filter { it.isCompleted }))

        // When
        val result = taskUseCase.getCompletedTasks().first()

        // Then
        assert(result.size == 1)
        assert(result.first().isCompleted == true)
        verify(taskRepository).getCompletedTasks()
    }

    @Test
    fun `insertTask calls repository insertTask`() = runTest {
        // Given
        val task = createTestTask("1", "Task 1")
        val performedBy = "test_user"

        // When
        taskUseCase.insertTask(task, performedBy)

        // Then
        verify(taskRepository).insertTask(task, performedBy)
    }

    @Test
    fun `updateTask calls repository updateTask`() = runTest {
        // Given
        val task = createTestTask("1", "Task 1")
        val performedBy = "test_user"

        // When
        taskUseCase.updateTask(task, performedBy)

        // Then
        verify(taskRepository).updateTask(task, performedBy)
    }

    @Test
    fun `toggleTaskCompletion calls repository updateTaskCompletion`() = runTest {
        // Given
        val taskId = "1"
        val performedBy = "test_user"

        // When
        taskUseCase.toggleTaskCompletion(taskId, performedBy)

        // Then
        verify(taskRepository).updateTaskCompletion(taskId, true, performedBy)
    }

    @Test
    fun `deleteTask calls repository softDeleteTask`() = runTest {
        // Given
        val taskId = "1"
        val performedBy = "test_user"

        // When
        taskUseCase.deleteTask(taskId, performedBy)

        // Then
        verify(taskRepository).softDeleteTask(taskId, performedBy)
    }

    @Test
    fun `getTasksCountForTaskList returns count from repository`() = runTest {
        // Given
        val taskListId = "list1"
        val count = 5
        whenever(taskRepository.getTasksCountForTaskList(taskListId)).thenReturn(count)

        // When
        val result = taskUseCase.getTasksCountForTaskList(taskListId)

        // Then
        assert(result == count)
        verify(taskRepository).getTasksCountForTaskList(taskListId)
    }

    @Test
    fun `getCompletedTasksCountForTaskList returns count from repository`() = runTest {
        // Given
        val taskListId = "list1"
        val count = 3
        whenever(taskRepository.getCompletedTasksCountForTaskList(taskListId)).thenReturn(count)

        // When
        val result = taskUseCase.getCompletedTasksCountForTaskList(taskListId)

        // Then
        assert(result == count)
        verify(taskRepository).getCompletedTasksCountForTaskList(taskListId)
    }

    private fun createTestTask(
        id: String,
        title: String,
        childId: String = "child1",
        isCompleted: Boolean = false
    ): Task {
        return Task(
            id = id,
            title = title,
            description = "Test description",
            category = "Test",
            priority = 2,
            childId = childId,
            isRecurring = false,
            isCompleted = isCompleted,
            createdAt = Date(),
            updatedAt = Date()
        )
    }
}
