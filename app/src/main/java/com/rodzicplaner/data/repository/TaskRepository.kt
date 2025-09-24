package com.rodzicplaner.data.repository

import com.rodzicplaner.data.database.dao.TaskDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.data.database.entities.AuditLog
import kotlinx.coroutines.flow.Flow
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val auditLogDao: AuditLogDao
) {
    fun getTasksByTaskList(taskListId: String): Flow<List<Task>> = 
        taskDao.getTasksByTaskList(taskListId)

    fun getTasksByChild(childId: String): Flow<List<Task>> = 
        taskDao.getTasksByChild(childId)

    suspend fun getTaskById(taskId: String): Task? = taskDao.getTaskById(taskId)

    fun getTaskByIdFlow(taskId: String): Flow<Task?> = taskDao.getTaskByIdFlow(taskId)

    fun getPendingTasks(): Flow<List<Task>> = taskDao.getPendingTasks()

    fun getCompletedTasks(): Flow<List<Task>> = taskDao.getCompletedTasks()

    fun getTasksByCategory(category: String): Flow<List<Task>> = 
        taskDao.getTasksByCategory(category)

    fun searchTasks(searchQuery: String): Flow<List<Task>> = 
        taskDao.searchTasks("%$searchQuery%")

    suspend fun insertTask(task: Task, performedBy: String) {
        val now = Date()
        val taskWithTimestamps = task.copy(
            createdAt = now,
            updatedAt = now
        )
        
        taskDao.insertTask(taskWithTimestamps)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = task.childId,
                operation = "create",
                entityType = "task",
                entityId = task.id,
                newValues = "{\"title\":\"${task.title}\",\"category\":\"${task.category}\"}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun updateTask(task: Task, performedBy: String) {
        val now = Date()
        val updatedTask = task.copy(updatedAt = now)
        
        taskDao.updateTask(updatedTask)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = task.childId,
                operation = "update",
                entityType = "task",
                entityId = task.id,
                newValues = "{\"title\":\"${task.title}\",\"isCompleted\":${task.isCompleted}}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun updateTaskCompletion(taskId: String, isCompleted: Boolean, performedBy: String) {
        val now = Date()
        val completedAt = if (isCompleted) now else null
        
        taskDao.updateTaskCompletion(taskId, isCompleted, completedAt, now)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = "", // Will be filled from task
                operation = if (isCompleted) "complete" else "uncomplete",
                entityType = "task",
                entityId = taskId,
                newValues = "{\"isCompleted\":$isCompleted,\"completedAt\":\"${completedAt}\"}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun softDeleteTask(taskId: String, performedBy: String) {
        val now = Date()
        taskDao.softDeleteTask(taskId, now)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = "", // Will be filled from task
                operation = "delete",
                entityType = "task",
                entityId = taskId,
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun getTasksCountForTaskList(taskListId: String): Int = 
        taskDao.getTasksCountForTaskList(taskListId)

    suspend fun getCompletedTasksCountForTaskList(taskListId: String): Int = 
        taskDao.getCompletedTasksCountForTaskList(taskListId)
}
