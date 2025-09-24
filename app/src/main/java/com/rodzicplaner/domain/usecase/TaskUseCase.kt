package com.rodzicplaner.domain.usecase

import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.data.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    fun getAllTasks(): Flow<List<Task>> = taskRepository.getAllTasks()

    fun getTasksByChild(childId: String): Flow<List<Task>> = 
        taskRepository.getTasksByChild(childId)

    fun getTasksByTaskList(taskListId: String): Flow<List<Task>> = 
        taskRepository.getTasksByTaskList(taskListId)

    suspend fun getTaskById(taskId: String): Task? = 
        taskRepository.getTaskById(taskId)

    fun getTaskByIdFlow(taskId: String): Flow<Task?> = 
        taskRepository.getTaskByIdFlow(taskId)

    fun getPendingTasks(): Flow<List<Task>> = taskRepository.getPendingTasks()

    fun getCompletedTasks(): Flow<List<Task>> = taskRepository.getCompletedTasks()

    fun getTasksByCategory(category: String): Flow<List<Task>> = 
        taskRepository.getTasksByCategory(category)

    fun searchTasks(searchQuery: String): Flow<List<Task>> = 
        taskRepository.searchTasks(searchQuery)

    suspend fun getTodayTasks(): List<Task> {
        // TODO: Implement logic to get today's tasks
        // For now, return empty list
        return emptyList()
    }

    suspend fun getTasksForDate(date: Date): List<Task> {
        // TODO: Implement logic to get tasks for specific date
        // For now, return empty list
        return emptyList()
    }

    suspend fun insertTask(task: Task, performedBy: String) {
        taskRepository.insertTask(task, performedBy)
    }

    suspend fun updateTask(task: Task, performedBy: String) {
        taskRepository.updateTask(task, performedBy)
    }

    suspend fun toggleTaskCompletion(taskId: String, performedBy: String = "user") {
        taskRepository.updateTaskCompletion(taskId, true, performedBy)
    }

    suspend fun deleteTask(taskId: String, performedBy: String = "user") {
        taskRepository.softDeleteTask(taskId, performedBy)
    }

    suspend fun getTasksCountForTaskList(taskListId: String): Int = 
        taskRepository.getTasksCountForTaskList(taskListId)

    suspend fun getCompletedTasksCountForTaskList(taskListId: String): Int = 
        taskRepository.getCompletedTasksCountForTaskList(taskListId)
}
