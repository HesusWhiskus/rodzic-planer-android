package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE taskListId = :taskListId AND isActive = 1 ORDER BY priority DESC, createdAt ASC")
    fun getTasksByTaskList(taskListId: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE childId = :childId AND isActive = 1 ORDER BY priority DESC, createdAt ASC")
    fun getTasksByChild(childId: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :taskId AND isActive = 1")
    suspend fun getTaskById(taskId: String): Task?

    @Query("SELECT * FROM tasks WHERE id = :taskId AND isActive = 1")
    fun getTaskByIdFlow(taskId: String): Flow<Task?>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND isActive = 1 ORDER BY priority DESC, createdAt ASC")
    fun getPendingTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 1 AND isActive = 1 ORDER BY completedAt DESC")
    fun getCompletedTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE category = :category AND isActive = 1 ORDER BY priority DESC, createdAt ASC")
    fun getTasksByCategory(category: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE title LIKE :searchQuery AND isActive = 1")
    fun searchTasks(searchQuery: String): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Query("UPDATE tasks SET isCompleted = :isCompleted, completedAt = :completedAt, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: String, isCompleted: Boolean, completedAt: java.util.Date?, updatedAt: java.util.Date)

    @Query("UPDATE tasks SET isActive = 0, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun softDeleteTask(taskId: String, updatedAt: java.util.Date)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun hardDeleteTask(taskId: String)

    @Query("SELECT COUNT(*) FROM tasks WHERE taskListId = :taskListId AND isActive = 1")
    suspend fun getTasksCountForTaskList(taskListId: String): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE taskListId = :taskListId AND isCompleted = 1 AND isActive = 1")
    suspend fun getCompletedTasksCountForTaskList(taskListId: String): Int

    @Query("SELECT * FROM tasks WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>
}
