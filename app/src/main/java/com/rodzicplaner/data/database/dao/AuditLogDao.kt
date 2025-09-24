package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.AuditLog
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs WHERE childId = :childId ORDER BY performedAt DESC")
    fun getAuditLogsByChild(childId: String): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE id = :logId")
    suspend fun getAuditLogById(logId: String): AuditLog?

    @Query("SELECT * FROM audit_logs WHERE operation = :operation ORDER BY performedAt DESC")
    fun getAuditLogsByOperation(operation: String): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE entityType = :entityType ORDER BY performedAt DESC")
    fun getAuditLogsByEntityType(entityType: String): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE performedBy = :performedBy ORDER BY performedAt DESC")
    fun getAuditLogsByUser(performedBy: String): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE performedAt BETWEEN :startDate AND :endDate ORDER BY performedAt DESC")
    fun getAuditLogsByDateRange(startDate: Long, endDate: Long): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE entityId = :entityId ORDER BY performedAt DESC")
    fun getAuditLogsByEntity(entityId: String): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(auditLog: AuditLog)

    @Update
    suspend fun updateAuditLog(auditLog: AuditLog)

    @Query("DELETE FROM audit_logs WHERE id = :logId")
    suspend fun deleteAuditLog(logId: String)

    @Query("DELETE FROM audit_logs WHERE performedAt < :cutoffDate")
    suspend fun deleteOldAuditLogs(cutoffDate: Long)

    @Query("SELECT COUNT(*) FROM audit_logs WHERE childId = :childId")
    suspend fun getAuditLogsCountForChild(childId: String): Int
}
