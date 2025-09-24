package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.TaskList
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskListDao {
    @Query("SELECT * FROM task_lists WHERE childId = :childId AND isActive = 1 ORDER BY createdAt DESC")
    fun getTaskListsByChild(childId: String): Flow<List<TaskList>>

    @Query("SELECT * FROM task_lists WHERE id = :taskListId AND isActive = 1")
    suspend fun getTaskListById(taskListId: String): TaskList?

    @Query("SELECT * FROM task_lists WHERE id = :taskListId AND isActive = 1")
    fun getTaskListByIdFlow(taskListId: String): Flow<TaskList?>

    @Query("SELECT * FROM task_lists WHERE category = :category AND isActive = 1 ORDER BY createdAt DESC")
    fun getTaskListsByCategory(category: String): Flow<List<TaskList>>

    @Query("SELECT * FROM task_lists WHERE isTemplate = 1 AND isActive = 1 ORDER BY createdAt DESC")
    fun getTemplateTaskLists(): Flow<List<TaskList>>

    @Query("SELECT * FROM task_lists WHERE isShared = 1 AND isActive = 1 ORDER BY createdAt DESC")
    fun getSharedTaskLists(): Flow<List<TaskList>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskList(taskList: TaskList)

    @Update
    suspend fun updateTaskList(taskList: TaskList)

    @Query("UPDATE task_lists SET isActive = 0, updatedAt = :updatedAt WHERE id = :taskListId")
    suspend fun softDeleteTaskList(taskListId: String, updatedAt: java.util.Date)

    @Query("DELETE FROM task_lists WHERE id = :taskListId")
    suspend fun hardDeleteTaskList(taskListId: String)

    @Query("SELECT COUNT(*) FROM task_lists WHERE childId = :childId AND isActive = 1")
    suspend fun getTaskListsCountForChild(childId: String): Int

    @Query("SELECT * FROM task_lists WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllTaskLists(): Flow<List<TaskList>>
}
