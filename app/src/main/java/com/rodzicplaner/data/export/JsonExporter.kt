package com.rodzicplaner.data.export

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.rodzicplaner.data.database.dao.*
import com.rodzicplaner.data.database.entities.*
import kotlinx.coroutines.flow.first
import java.security.MessageDigest
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonExporter @Inject constructor(
    private val childDao: ChildDao,
    private val taskListDao: TaskListDao,
    private val taskDao: TaskDao,
    private val alarmDao: AlarmDao,
    private val calendarNoteDao: CalendarNoteDao,
    private val completionDao: CompletionDao
) {
    private val gson: Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        .create()

    suspend fun exportAllData(exportedBy: String, deviceId: String): String {
        val now = Date()
        
        // Collect all data
        val children = childDao.getAllActiveChildren().first()
        val taskLists = taskListDao.getAllTaskLists().first()
        val tasks = taskDao.getAllTasks().first()
        val alarms = alarmDao.getAllAlarms().first()
        val calendarNotes = calendarNoteDao.getAllNotes().first()
        val completions = completionDao.getAllCompletions().first()

        // Convert to export models
        val childrenExport = children.map { it.toExportModel() }
        val taskListsExport = taskLists.map { it.toExportModel() }
        val tasksExport = tasks.map { it.toExportModel() }
        val alarmsExport = alarms.map { it.toExportModel() }
        val calendarNotesExport = calendarNotes.map { it.toExportModel() }
        val completionsExport = completions.map { it.toExportModel() }

        // Create export data
        val exportData = ExportData(
            exportedAt = now,
            exportedBy = exportedBy,
            deviceId = deviceId,
            children = childrenExport,
            taskLists = taskListsExport,
            tasks = tasksExport,
            alarms = alarmsExport,
            calendarNotes = calendarNotesExport,
            completions = completionsExport,
            checksum = "" // Will be calculated after JSON creation
        )

        // Convert to JSON
        val json = gson.toJson(exportData)
        
        // Calculate checksum
        val checksum = calculateChecksum(json)
        
        // Update export data with checksum
        val finalExportData = exportData.copy(checksum = checksum)
        
        return gson.toJson(finalExportData)
    }

    suspend fun exportChildData(childId: String, exportedBy: String, deviceId: String): String {
        val now = Date()
        
        // Collect child-specific data
        val child = childDao.getChildById(childId) ?: throw IllegalArgumentException("Child not found")
        val taskLists = taskListDao.getTaskListsByChild(childId).first()
        val tasks = taskDao.getTasksByChild(childId).first()
        val alarms = alarmDao.getEnabledAlarmsForChild(childId).first()
        val calendarNotes = calendarNoteDao.getNotesByChild(childId).first()
        val completions = completionDao.getCompletionsByChild(childId).first()

        // Convert to export models
        val childrenExport = listOf(child.toExportModel())
        val taskListsExport = taskLists.map { it.toExportModel() }
        val tasksExport = tasks.map { it.toExportModel() }
        val alarmsExport = alarms.map { it.toExportModel() }
        val calendarNotesExport = calendarNotes.map { it.toExportModel() }
        val completionsExport = completions.map { it.toExportModel() }

        // Create export data
        val exportData = ExportData(
            exportedAt = now,
            exportedBy = exportedBy,
            deviceId = deviceId,
            children = childrenExport,
            taskLists = taskListsExport,
            tasks = tasksExport,
            alarms = alarmsExport,
            calendarNotes = calendarNotesExport,
            completions = completionsExport,
            checksum = ""
        )

        // Convert to JSON
        val json = gson.toJson(exportData)
        
        // Calculate checksum
        val checksum = calculateChecksum(json)
        
        // Update export data with checksum
        val finalExportData = exportData.copy(checksum = checksum)
        
        return gson.toJson(finalExportData)
    }

    private fun calculateChecksum(json: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(json.toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }

    // Extension functions to convert entities to export models
    private fun Child.toExportModel() = ChildExport(
        id = id,
        name = name,
        birthDate = birthDate.time,
        ageInMonths = ageInMonths,
        ageInYears = ageInYears,
        profileImagePath = profileImagePath,
        favoriteColor = favoriteColor,
        preferredLanguage = preferredLanguage,
        createdAt = createdAt.time,
        updatedAt = updatedAt.time
    )

    private fun TaskList.toExportModel() = TaskListExport(
        id = id,
        childId = childId,
        name = name,
        description = description,
        category = category,
        isTemplate = isTemplate,
        isShared = isShared,
        sharedBy = sharedBy,
        createdAt = createdAt.time,
        updatedAt = updatedAt.time
    )

    private fun Task.toExportModel() = TaskExport(
        id = id,
        taskListId = taskListId,
        childId = childId,
        title = title,
        description = description,
        category = category,
        priority = priority,
        estimatedDuration = estimatedDuration,
        isCompleted = isCompleted,
        completedAt = completedAt?.time,
        createdAt = createdAt.time,
        updatedAt = updatedAt.time
    )

    private fun Alarm.toExportModel() = AlarmExport(
        id = id,
        taskId = taskId,
        childId = childId,
        alarmType = alarmType,
        exactTime = exactTime?.time,
        startTime = startTime?.time,
        endTime = endTime?.time,
        repeatPattern = repeatPattern,
        repeatDays = repeatDays,
        soundUri = soundUri,
        vibrationEnabled = vibrationEnabled,
        isEnabled = isEnabled,
        createdAt = createdAt.time,
        updatedAt = updatedAt.time
    )

    private fun CalendarNote.toExportModel() = CalendarNoteExport(
        id = id,
        childId = childId,
        date = date.time,
        title = title,
        content = content,
        category = category,
        isImportant = isImportant,
        tags = tags,
        createdAt = createdAt.time,
        updatedAt = updatedAt.time
    )

    private fun Completion.toExportModel() = CompletionExport(
        id = id,
        taskId = taskId,
        childId = childId,
        completedAt = completedAt.time,
        duration = duration,
        notes = notes,
        rating = rating,
        completedBy = completedBy,
        createdAt = createdAt.time
    )
}
