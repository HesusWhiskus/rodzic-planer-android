package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.Child
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDao {
    @Query("SELECT * FROM children WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActiveChildren(): Flow<List<Child>>

    @Query("SELECT * FROM children WHERE id = :childId AND isActive = 1")
    suspend fun getChildById(childId: String): Child?

    @Query("SELECT * FROM children WHERE id = :childId AND isActive = 1")
    fun getChildByIdFlow(childId: String): Flow<Child?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChild(child: Child)

    @Update
    suspend fun updateChild(child: Child)

    @Query("UPDATE children SET isActive = 0, updatedAt = :updatedAt WHERE id = :childId")
    suspend fun softDeleteChild(childId: String, updatedAt: Long)

    @Query("DELETE FROM children WHERE id = :childId")
    suspend fun hardDeleteChild(childId: String)

    @Query("SELECT COUNT(*) FROM children WHERE isActive = 1")
    suspend fun getActiveChildrenCount(): Int

    @Query("SELECT * FROM children WHERE name LIKE :searchQuery AND isActive = 1")
    fun searchChildren(searchQuery: String): Flow<List<Child>>
}
