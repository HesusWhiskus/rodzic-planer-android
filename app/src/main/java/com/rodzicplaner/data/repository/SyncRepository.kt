package com.rodzicplaner.data.repository

import com.rodzicplaner.data.database.dao.SyncLogDao
import com.rodzicplaner.data.database.entities.SyncLog
import com.rodzicplaner.data.export.JsonExporter
import com.rodzicplaner.data.export.JsonImporter
import kotlinx.coroutines.flow.Flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val jsonExporter: JsonExporter,
    private val jsonImporter: JsonImporter,
    private val syncLogDao: SyncLogDao
) {
    suspend fun exportAllData(exportedBy: String, deviceId: String): String {
        val now = Date()
        
        try {
            val json = jsonExporter.exportAllData(exportedBy, deviceId)
            
            // Log successful export
            syncLogDao.insertSyncLog(
                SyncLog(
                    id = UUID.randomUUID().toString(),
                    operation = "export",
                    entityType = "all",
                    entityId = "all",
                    status = "success",
                    performedBy = exportedBy,
                    performedAt = now,
                    dataSize = json.length.toLong()
                )
            )
            
            return json
        } catch (e: Exception) {
            // Log failed export
            syncLogDao.insertSyncLog(
                SyncLog(
                    id = UUID.randomUUID().toString(),
                    operation = "export",
                    entityType = "all",
                    entityId = "all",
                    status = "failed",
                    errorMessage = e.message,
                    performedBy = exportedBy,
                    performedAt = now
                )
            )
            throw e
        }
    }

    suspend fun exportChildData(childId: String, exportedBy: String, deviceId: String): String {
        val now = Date()
        
        try {
            val json = jsonExporter.exportChildData(childId, exportedBy, deviceId)
            
            // Log successful export
            syncLogDao.insertSyncLog(
                SyncLog(
                    id = UUID.randomUUID().toString(),
                    operation = "export",
                    entityType = "child",
                    entityId = childId,
                    status = "success",
                    performedBy = exportedBy,
                    performedAt = now,
                    dataSize = json.length.toLong()
                )
            )
            
            return json
        } catch (e: Exception) {
            // Log failed export
            syncLogDao.insertSyncLog(
                SyncLog(
                    id = UUID.randomUUID().toString(),
                    operation = "export",
                    entityType = "child",
                    entityId = childId,
                    status = "failed",
                    errorMessage = e.message,
                    performedBy = exportedBy,
                    performedAt = now
                )
            )
            throw e
        }
    }

    suspend fun importData(json: String, importedBy: String): JsonImporter.ImportResult {
        return jsonImporter.importData(json, importedBy)
    }

    fun getAllSyncLogs(): Flow<List<SyncLog>> = syncLogDao.getAllSyncLogs()

    fun getSyncLogsByOperation(operation: String): Flow<List<SyncLog>> = 
        syncLogDao.getSyncLogsByOperation(operation)

    fun getSyncLogsByStatus(status: String): Flow<List<SyncLog>> = 
        syncLogDao.getSyncLogsByStatus(status)

    fun getSyncLogsByUser(performedBy: String): Flow<List<SyncLog>> = 
        syncLogDao.getSyncLogsByUser(performedBy)

    suspend fun getSyncLogsCountByStatus(status: String): Int = 
        syncLogDao.getSyncLogsCountByStatus(status)

    suspend fun deleteOldSyncLogs(cutoffDate: Date) {
        syncLogDao.deleteOldSyncLogs(cutoffDate)
    }
}
