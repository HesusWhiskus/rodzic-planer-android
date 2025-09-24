package com.rodzicplaner.data.export

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.rodzicplaner.data.database.dao.*
import com.rodzicplaner.data.database.entities.*
import java.security.MessageDigest
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonImporter @Inject constructor(
    private val childDao: ChildDao,
    private val taskListDao: TaskListDao,
    private val taskDao: TaskDao,
    private val alarmDao: AlarmDao,
    private val calendarNoteDao: CalendarNoteDao,
    private val completionDao: CompletionDao,
    private val syncLogDao: SyncLogDao
) {
    private val gson: Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        .create()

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

    suspend fun importData(json: String, importedBy: String): ImportResult {
        return try {
            // Parse JSON
            val exportData = gson.fromJson(json, ExportData::class.java)
            
            // Validate checksum
            if (!validateChecksum(json, exportData.checksum)) {
                return ImportResult(
                    success = false,
                    message = "Checksum validation failed - data may be corrupted"
                )
            }
            
            // Validate version
            if (exportData.version != "1.0") {
                return ImportResult(
                    success = false,
                    message = "Unsupported export version: ${exportData.version}"
                )
            }
            
            // Import data
            val childrenCount = importChildren(exportData.children, importedBy)
            val taskListsCount = importTaskLists(exportData.taskLists, importedBy)
            val tasksCount = importTasks(exportData.tasks, importedBy)
            val alarmsCount = importAlarms(exportData.alarms, importedBy)
            val notesCount = importCalendarNotes(exportData.calendarNotes, importedBy)
            val completionsCount = importCompletions(exportData.completions, importedBy)
            
            // Log import
            syncLogDao.insertSyncLog(
                SyncLog(
                    id = UUID.randomUUID().toString(),
                    operation = "import",
                    entityType = "all",
                    entityId = "all",
                    status = "success",
                    performedBy = importedBy,
                    performedAt = Date(),
                    dataSize = json.length.toLong()
                )
            )
            
            ImportResult(
                success = true,
                message = "Import completed successfully",
                importedChildren = childrenCount,
                importedTaskLists = taskListsCount,
                importedTasks = tasksCount,
                importedAlarms = alarmsCount,
                importedNotes = notesCount,
                importedCompletions = completionsCount
            )
            
        } catch (e: JsonSyntaxException) {
            ImportResult(
                success = false,
                message = "Invalid JSON format: ${e.message}"
            )
        } catch (e: Exception) {
            // Log error
            syncLogDao.insertSyncLog(
                SyncLog(
                    id = UUID.randomUUID().toString(),
                    operation = "import",
                    entityType = "all",
                    entityId = "all",
                    status = "failed",
                    errorMessage = e.message,
                    performedBy = importedBy,
                    performedAt = Date()
                )
            )
            
            ImportResult(
                success = false,
                message = "Import failed: ${e.message}"
            )
        }
    }

    private fun validateChecksum(json: String, expectedChecksum: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(json.toByteArray())
        val calculatedChecksum = Base64.getEncoder().encodeToString(hash)
        return calculatedChecksum == expectedChecksum
    }

    private suspend fun importChildren(children: List<ChildExport>, importedBy: String): Int {
        var count = 0
        for (childExport in children) {
            val child = childExport.toEntity()
            childDao.insertChild(child)
            count++
        }
        return count
    }

    private suspend fun importTaskLists(taskLists: List<TaskListExport>, importedBy: String): Int {
        var count = 0
        for (taskListExport in taskLists) {
            val taskList = taskListExport.toEntity()
            taskListDao.insertTaskList(taskList)
            count++
        }
        return count
    }

    private suspend fun importTasks(tasks: List<TaskExport>, importedBy: String): Int {
        var count = 0
        for (taskExport in tasks) {
            val task = taskExport.toEntity()
            taskDao.insertTask(task)
            count++
        }
        return count
    }

    private suspend fun importAlarms(alarms: List<AlarmExport>, importedBy: String): Int {
        var count = 0
        for (alarmExport in alarms) {
            val alarm = alarmExport.toEntity()
            alarmDao.insertAlarm(alarm)
            count++
        }
        return count
    }

    private suspend fun importCalendarNotes(notes: List<CalendarNoteExport>, importedBy: String): Int {
        var count = 0
        for (noteExport in notes) {
            val note = noteExport.toEntity()
            calendarNoteDao.insertNote(note)
            count++
        }
        return count
    }

    private suspend fun importCompletions(completions: List<CompletionExport>, importedBy: String): Int {
        var count = 0
        for (completionExport in completions) {
            val completion = completionExport.toEntity()
            completionDao.insertCompletion(completion)
            count++
        }
        return count
    }

    // Extension functions to convert export models to entities
    private fun ChildExport.toEntity() = Child(
        id = id,
        name = name,
        birthDate = Date(birthDate),
        ageInMonths = ageInMonths,
        ageInYears = ageInYears,
        profileImagePath = profileImagePath,
        favoriteColor = favoriteColor,
        preferredLanguage = preferredLanguage,
        createdAt = Date(createdAt),
        updatedAt = Date(updatedAt),
        isActive = true
    )

    private fun TaskListExport.toEntity() = TaskList(
        id = id,
        childId = childId,
        name = name,
        description = description,
        category = category,
        isTemplate = isTemplate,
        isShared = isShared,
        sharedBy = sharedBy,
        createdAt = Date(createdAt),
        updatedAt = Date(updatedAt),
        isActive = true
    )

    private fun TaskExport.toEntity() = Task(
        id = id,
        taskListId = taskListId,
        childId = childId,
        title = title,
        description = description,
        category = category,
        priority = priority,
        estimatedDuration = estimatedDuration,
        isCompleted = isCompleted,
        completedAt = completedAt?.let { Date(it) },
        createdAt = Date(createdAt),
        updatedAt = Date(updatedAt),
        isActive = true
    )

    private fun AlarmExport.toEntity() = Alarm(
        id = id,
        taskId = taskId,
        childId = childId,
        alarmType = alarmType,
        exactTime = exactTime?.let { Date(it) },
        startTime = startTime?.let { Date(it) },
        endTime = endTime?.let { Date(it) },
        repeatPattern = repeatPattern,
        repeatDays = repeatDays,
        soundUri = soundUri,
        vibrationEnabled = vibrationEnabled,
        isEnabled = isEnabled,
        createdAt = Date(createdAt),
        updatedAt = Date(updatedAt)
    )

    private fun CalendarNoteExport.toEntity() = CalendarNote(
        id = id,
        childId = childId,
        date = Date(date),
        title = title,
        content = content,
        category = category,
        isImportant = isImportant,
        tags = tags,
        createdAt = Date(createdAt),
        updatedAt = Date(updatedAt),
        isActive = true
    )

    private fun CompletionExport.toEntity() = Completion(
        id = id,
        taskId = taskId,
        childId = childId,
        completedAt = Date(completedAt),
        duration = duration,
        notes = notes,
        rating = rating,
        completedBy = completedBy,
        createdAt = Date(createdAt)
    )
}
