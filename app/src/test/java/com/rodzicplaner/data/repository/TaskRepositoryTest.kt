package com.rodzicplaner.data.repository

import com.rodzicplaner.data.database.dao.TaskDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.database.entities.Task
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
class TaskRepositoryTest {

    @Mock
    private lateinit var taskDao: TaskDao

    @Mock
    private lateinit var auditLogDao: AuditLogDao

    private lateinit var taskRepository: TaskRepository

    @Before
    fun setup() {
        taskRepository = TaskRepository(taskDao, auditLogDao)
    }

    @Test
    fun `getAllTasks returns all tasks`() = runTest {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1"),
            createTestTask("2", "Task 2")
        )
        whenever(taskDao.getAllTasks()).thenReturn(flowOf(tasks))

        // When
        val result = taskRepository.getAllTasks().first()

        // Then
        assert(result.size == 2)
        verify(taskDao).getAllTasks()
    }

    @Test
    fun `getTasksByChild returns tasks for specific child`() = runTest {
        // Given
        val childId = "child1"
        val tasks = listOf(createTestTask("1", "Task 1", childId))
        whenever(taskDao.getTasksByChild(childId)).thenReturn(flowOf(tasks))

        // When
        val result = taskRepository.getTasksByChild(childId).first()

        // Then
        assert(result.size == 1)
        assert(result.first().childId == childId)
        verify(taskDao).getTasksByChild(childId)
    }

    @Test
    fun `getPendingTasks returns only pending tasks`() = runTest {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1", isCompleted = false),
            createTestTask("2", "Task 2", isCompleted = true)
        )
        whenever(taskDao.getPendingTasks()).thenReturn(flowOf(tasks.filter { !it.isCompleted }))

        // When
        val result = taskRepository.getPendingTasks().first()

        // Then
        assert(result.size == 1)
        assert(result.first().isCompleted == false)
        verify(taskDao).getPendingTasks()
    }

    @Test
    fun `getCompletedTasks returns only completed tasks`() = runTest {
        // Given
        val tasks = listOf(
            createTestTask("1", "Task 1", isCompleted = false),
            createTestTask("2", "Task 2", isCompleted = true)
        )
        whenever(taskDao.getCompletedTasks()).thenReturn(flowOf(tasks.filter { it.isCompleted }))

        // When
        val result = taskRepository.getCompletedTasks().first()

        // Then
        assert(result.size == 1)
        assert(result.first().isCompleted == true)
        verify(taskDao).getCompletedTasks()
    }

    @Test
    fun `insertTask saves task and logs audit`() = runTest {
        // Given
        val task = createTestTask("1", "Task 1")
        val performedBy = "test_user"

        // When
        taskRepository.insertTask(task, performedBy)

        // Then
        verify(taskDao).insertTask(task)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `updateTask updates task and logs audit`() = runTest {
        // Given
        val task = createTestTask("1", "Task 1")
        val performedBy = "test_user"

        // When
        taskRepository.updateTask(task, performedBy)

        // Then
        verify(taskDao).updateTask(task)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `toggleTaskCompletion updates completion status`() = runTest {
        // Given
        val taskId = "1"
        val isCompleted = true
        val performedBy = "test_user"

        // When
        taskRepository.updateTaskCompletion(taskId, isCompleted, performedBy)

        // Then
        verify(taskDao).updateTaskCompletion(taskId, isCompleted)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `softDeleteTask marks task as deleted`() = runTest {
        // Given
        val taskId = "1"
        val performedBy = "test_user"

        // When
        taskRepository.softDeleteTask(taskId, performedBy)

        // Then
        verify(taskDao).softDeleteTask(taskId)
        verify(auditLogDao).insertAuditLog(any())
    }

    @Test
    fun `getTasksCountForTaskList returns correct count`() = runTest {
        // Given
        val taskListId = "list1"
        val count = 3
        whenever(taskDao.getTasksCountForTaskList(taskListId)).thenReturn(count)

        // When
        val result = taskRepository.getTasksCountForTaskList(taskListId)

        // Then
        assert(result == count)
        verify(taskDao).getTasksCountForTaskList(taskListId)
    }

    @Test
    fun `getCompletedTasksCountForTaskList returns correct count`() = runTest {
        // Given
        val taskListId = "list1"
        val count = 2
        whenever(taskDao.getCompletedTasksCountForTaskList(taskListId)).thenReturn(count)

        // When
        val result = taskRepository.getCompletedTasksCountForTaskList(taskListId)

        // Then
        assert(result == count)
        verify(taskDao).getCompletedTasksCountForTaskList(taskListId)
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
