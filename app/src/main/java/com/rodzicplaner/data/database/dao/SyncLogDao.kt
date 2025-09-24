package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.SyncLog
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncLogDao {
    @Query("SELECT * FROM sync_logs ORDER BY performedAt DESC")
    fun getAllSyncLogs(): Flow<List<SyncLog>>

    @Query("SELECT * FROM sync_logs WHERE id = :logId")
    suspend fun getSyncLogById(logId: String): SyncLog?

    @Query("SELECT * FROM sync_logs WHERE operation = :operation ORDER BY performedAt DESC")
    fun getSyncLogsByOperation(operation: String): Flow<List<SyncLog>>

    @Query("SELECT * FROM sync_logs WHERE entityType = :entityType ORDER BY performedAt DESC")
    fun getSyncLogsByEntityType(entityType: String): Flow<List<SyncLog>>

    @Query("SELECT * FROM sync_logs WHERE status = :status ORDER BY performedAt DESC")
    fun getSyncLogsByStatus(status: String): Flow<List<SyncLog>>

    @Query("SELECT * FROM sync_logs WHERE performedBy = :performedBy ORDER BY performedAt DESC")
    fun getSyncLogsByUser(performedBy: String): Flow<List<SyncLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncLog(syncLog: SyncLog)

    @Update
    suspend fun updateSyncLog(syncLog: SyncLog)

    @Query("DELETE FROM sync_logs WHERE id = :logId")
    suspend fun deleteSyncLog(logId: String)

    @Query("DELETE FROM sync_logs WHERE performedAt < :cutoffDate")
    suspend fun deleteOldSyncLogs(cutoffDate: java.util.Date)

    @Query("SELECT COUNT(*) FROM sync_logs WHERE status = :status")
    suspend fun getSyncLogsCountByStatus(status: String): Int
}
