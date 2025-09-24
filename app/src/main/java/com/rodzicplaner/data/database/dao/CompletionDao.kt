package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.Completion
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface CompletionDao {
    @Query("SELECT * FROM completions WHERE taskId = :taskId ORDER BY completedAt DESC")
    fun getCompletionsByTask(taskId: String): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE childId = :childId ORDER BY completedAt DESC")
    fun getCompletionsByChild(childId: String): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE id = :completionId")
    suspend fun getCompletionById(completionId: String): Completion?

    @Query("SELECT * FROM completions WHERE completedAt BETWEEN :startDate AND :endDate ORDER BY completedAt DESC")
    fun getCompletionsByDateRange(startDate: Date, endDate: Date): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE completedBy = :completedBy ORDER BY completedAt DESC")
    fun getCompletionsByUser(completedBy: String): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE rating = :rating ORDER BY completedAt DESC")
    fun getCompletionsByRating(rating: Int): Flow<List<Completion>>

    @Query("SELECT AVG(rating) FROM completions WHERE taskId = :taskId AND rating IS NOT NULL")
    suspend fun getAverageRatingForTask(taskId: String): Double?

    @Query("SELECT COUNT(*) FROM completions WHERE taskId = :taskId")
    suspend fun getCompletionsCountForTask(taskId: String): Int

    @Query("SELECT COUNT(*) FROM completions WHERE childId = :childId")
    suspend fun getCompletionsCountForChild(childId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: Completion)

    @Update
    suspend fun updateCompletion(completion: Completion)

    @Query("DELETE FROM completions WHERE id = :completionId")
    suspend fun deleteCompletion(completionId: String)

    @Query("DELETE FROM completions WHERE taskId = :taskId")
    suspend fun deleteCompletionsForTask(taskId: String)

    @Query("SELECT * FROM completions ORDER BY createdAt DESC")
    fun getAllCompletions(): Flow<List<Completion>>
}
