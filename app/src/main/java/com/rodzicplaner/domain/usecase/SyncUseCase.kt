package com.rodzicplaner.domain.usecase

import com.rodzicplaner.data.export.FileManager
import com.rodzicplaner.data.export.JsonImporter
import com.rodzicplaner.data.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncUseCase @Inject constructor(
    private val syncRepository: SyncRepository,
    private val fileManager: FileManager
) {
    data class ExportResult(
        val success: Boolean,
        val message: String,
        val filePath: String? = null,
        val fileSize: Long = 0L
    )

    data class ImportResult(
        val success: Boolean,
        val message: String,
        val importedChildren: Int = 0,
        val importedTaskLists: Int = 0,
        val importedTasks: Int = 0,
        val importedAlarms: Int = 0,
        val importedNotes: Int = 0,
        val importedCompletions: Int = 0
    )

    suspend fun exportAllData(exportedBy: String, deviceId: String, saveToFile: Boolean = true): ExportResult {
        return try {
            val json = syncRepository.exportAllData(exportedBy, deviceId)
            
            if (saveToFile) {
                val filePath = fileManager.saveExportToFile(json)
                val fileSize = fileManager.getFileSize(filePath)
                
                ExportResult(
                    success = true,
                    message = "Export completed successfully",
                    filePath = filePath,
                    fileSize = fileSize
                )
            } else {
                ExportResult(
                    success = true,
                    message = "Export completed successfully",
                    fileSize = json.length.toLong()
                )
            }
        } catch (e: Exception) {
            ExportResult(
                success = false,
                message = "Export failed: ${e.message}"
            )
        }
    }

    suspend fun exportChildData(childId: String, exportedBy: String, deviceId: String, saveToFile: Boolean = true): ExportResult {
        return try {
            val json = syncRepository.exportChildData(childId, exportedBy, deviceId)
            
            if (saveToFile) {
                val filename = "child_${childId}_export_${System.currentTimeMillis()}.json"
                val filePath = fileManager.saveExportToFile(json, filename)
                val fileSize = fileManager.getFileSize(filePath)
                
                ExportResult(
                    success = true,
                    message = "Child data export completed successfully",
                    filePath = filePath,
                    fileSize = fileSize
                )
            } else {
                ExportResult(
                    success = true,
                    message = "Child data export completed successfully",
                    fileSize = json.length.toLong()
                )
            }
        } catch (e: Exception) {
            ExportResult(
                success = false,
                message = "Child data export failed: ${e.message}"
            )
        }
    }

    suspend fun importDataFromFile(filePath: String, importedBy: String): ImportResult {
        return try {
            // Validate file
            if (!fileManager.validateJsonFile(filePath)) {
                return ImportResult(
                    success = false,
                    message = "Invalid JSON file format"
                )
            }
            
            // Load and import data
            val json = fileManager.loadImportFromFile(filePath)
            val result = syncRepository.importData(json, importedBy)
            
            ImportResult(
                success = result.success,
                message = result.message,
                importedChildren = result.importedChildren,
                importedTaskLists = result.importedTaskLists,
                importedTasks = result.importedTasks,
                importedAlarms = result.importedAlarms,
                importedNotes = result.importedNotes,
                importedCompletions = result.importedCompletions
            )
        } catch (e: Exception) {
            ImportResult(
                success = false,
                message = "Import failed: ${e.message}"
            )
        }
    }

    suspend fun importDataFromJson(json: String, importedBy: String): ImportResult {
        return try {
            val result = syncRepository.importData(json, importedBy)
            
            ImportResult(
                success = result.success,
                message = result.message,
                importedChildren = result.importedChildren,
                importedTaskLists = result.importedTaskLists,
                importedTasks = result.importedTasks,
                importedAlarms = result.importedAlarms,
                importedNotes = result.importedNotes,
                importedCompletions = result.importedCompletions
            )
        } catch (e: Exception) {
            ImportResult(
                success = false,
                message = "Import failed: ${e.message}"
            )
        }
    }

    fun getExportFiles(): List<String> {
        return fileManager.listExportFiles().map { it.absolutePath }
    }

    fun deleteExportFile(filename: String): Boolean {
        return fileManager.deleteExportFile(filename)
    }

    fun getSyncLogs(): Flow<List<com.rodzicplaner.data.database.entities.SyncLog>> {
        return syncRepository.getAllSyncLogs()
    }

    fun getSyncLogsByOperation(operation: String): Flow<List<com.rodzicplaner.data.database.entities.SyncLog>> {
        return syncRepository.getSyncLogsByOperation(operation)
    }

    suspend fun cleanupOldSyncLogs(daysToKeep: Int = 30) {
        val cutoffDate = Date(System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L))
        syncRepository.deleteOldSyncLogs(cutoffDate)
    }
}
