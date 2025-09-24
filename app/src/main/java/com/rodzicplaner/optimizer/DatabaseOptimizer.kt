package com.rodzicplaner.optimizer

import com.rodzicplaner.data.database.RodzicPlanerDatabase
import com.rodzicplaner.data.database.dao.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseOptimizer @Inject constructor(
    private val database: RodzicPlanerDatabase
) {
    
    private val childDao = database.childDao()
    private val taskDao = database.taskDao()
    private val calendarNoteDao = database.calendarNoteDao()
    private val alarmDao = database.alarmDao()
    private val completionDao = database.completionDao()
    private val syncLogDao = database.syncLogDao()
    private val auditLogDao = database.auditLogDao()

    suspend fun optimizeDatabase(): OptimizationResult {
        return withContext(Dispatchers.IO) {
            val results = mutableListOf<String>()
            var totalSpaceSaved = 0L

            try {
                // Clean up old audit logs (keep only last 30 days)
                val auditLogsDeleted = auditLogDao.cleanupOldAuditLogs(30)
                results.add("Cleaned up $auditLogsDeleted old audit logs")
                totalSpaceSaved += auditLogsDeleted * 200 // Estimate 200 bytes per log

                // Clean up old sync logs (keep only last 7 days)
                val syncLogsDeleted = syncLogDao.cleanupOldSyncLogs(7)
                results.add("Cleaned up $syncLogsDeleted old sync logs")
                totalSpaceSaved += syncLogsDeleted * 150 // Estimate 150 bytes per log

                // Clean up old completion records (keep only last 90 days)
                val completionsDeleted = completionDao.cleanupOldCompletions(90)
                results.add("Cleaned up $completionsDeleted old completion records")
                totalSpaceSaved += completionsDeleted * 100 // Estimate 100 bytes per record

                // Vacuum database to reclaim space
                database.openHelper.writableDatabase.execSQL("VACUUM")
                results.add("Database vacuumed to reclaim space")

                // Analyze database for better query planning
                database.openHelper.writableDatabase.execSQL("ANALYZE")
                results.add("Database analyzed for query optimization")

                // Reindex database
                database.openHelper.writableDatabase.execSQL("REINDEX")
                results.add("Database reindexed")

                OptimizationResult(
                    success = true,
                    spaceSaved = totalSpaceSaved,
                    operations = results,
                    message = "Database optimization completed successfully"
                )

            } catch (e: Exception) {
                OptimizationResult(
                    success = false,
                    spaceSaved = totalSpaceSaved,
                    operations = results,
                    message = "Database optimization failed: ${e.message}"
                )
            }
        }
    }

    suspend fun getDatabaseStats(): DatabaseStats {
        return withContext(Dispatchers.IO) {
            val childCount = childDao.getActiveChildrenCount()
            val taskCount = taskDao.getTasksCount()
            val noteCount = calendarNoteDao.getNotesCount()
            val alarmCount = alarmDao.getAlarmsCount()
            val completionCount = completionDao.getCompletionsCount()
            val syncLogCount = syncLogDao.getSyncLogsCount()
            val auditLogCount = auditLogDao.getAuditLogsCount()

            val totalRecords = childCount + taskCount + noteCount + alarmCount + completionCount + syncLogCount + auditLogCount

            DatabaseStats(
                childCount = childCount,
                taskCount = taskCount,
                noteCount = noteCount,
                alarmCount = alarmCount,
                completionCount = completionCount,
                syncLogCount = syncLogCount,
                auditLogCount = auditLogCount,
                totalRecords = totalRecords
            )
        }
    }

    suspend fun shouldOptimize(): Boolean {
        val stats = getDatabaseStats()
        
        // Optimize if there are more than 1000 audit logs or 500 sync logs
        return stats.auditLogCount > 1000 || stats.syncLogCount > 500
    }

    suspend fun getDatabaseSize(): Long {
        return withContext(Dispatchers.IO) {
            try {
                val dbFile = database.openHelper.writableDatabase.path
                val file = java.io.File(dbFile)
                file.length()
            } catch (e: Exception) {
                0L
            }
        }
    }

    suspend fun compactDatabase(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Vacuum database
                database.openHelper.writableDatabase.execSQL("VACUUM")
                
                // Analyze database
                database.openHelper.writableDatabase.execSQL("ANALYZE")
                
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}

data class OptimizationResult(
    val success: Boolean,
    val spaceSaved: Long,
    val operations: List<String>,
    val message: String
)

data class DatabaseStats(
    val childCount: Int,
    val taskCount: Int,
    val noteCount: Int,
    val alarmCount: Int,
    val completionCount: Int,
    val syncLogCount: Int,
    val auditLogCount: Int,
    val totalRecords: Int
)
