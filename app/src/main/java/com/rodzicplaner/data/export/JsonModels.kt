package com.rodzicplaner.data.export

import com.google.gson.annotations.SerializedName
import java.util.Date

// Base model for all export data
data class ExportData(
    @SerializedName("version")
    val version: String = "1.0",
    @SerializedName("exportedAt")
    val exportedAt: Date,
    @SerializedName("exportedBy")
    val exportedBy: String,
    @SerializedName("deviceId")
    val deviceId: String,
    @SerializedName("children")
    val children: List<ChildExport>,
    @SerializedName("taskLists")
    val taskLists: List<TaskListExport>,
    @SerializedName("tasks")
    val tasks: List<TaskExport>,
    @SerializedName("alarms")
    val alarms: List<AlarmExport>,
    @SerializedName("calendarNotes")
    val calendarNotes: List<CalendarNoteExport>,
    @SerializedName("completions")
    val completions: List<CompletionExport>,
    @SerializedName("checksum")
    val checksum: String
)

// Child export model
data class ChildExport(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("birthDate")
    val birthDate: Long, // timestamp
    @SerializedName("ageInMonths")
    val ageInMonths: Int,
    @SerializedName("ageInYears")
    val ageInYears: Int,
    @SerializedName("profileImagePath")
    val profileImagePath: String? = null,
    @SerializedName("favoriteColor")
    val favoriteColor: String? = null,
    @SerializedName("preferredLanguage")
    val preferredLanguage: String = "pl",
    @SerializedName("createdAt")
    val createdAt: Long, // timestamp
    @SerializedName("updatedAt")
    val updatedAt: Long // timestamp
)

// TaskList export model
data class TaskListExport(
    @SerializedName("id")
    val id: String,
    @SerializedName("childId")
    val childId: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("category")
    val category: String,
    @SerializedName("isTemplate")
    val isTemplate: Boolean = false,
    @SerializedName("isShared")
    val isShared: Boolean = false,
    @SerializedName("sharedBy")
    val sharedBy: String? = null,
    @SerializedName("createdAt")
    val createdAt: Long, // timestamp
    @SerializedName("updatedAt")
    val updatedAt: Long // timestamp
)

// Task export model
data class TaskExport(
    @SerializedName("id")
    val id: String,
    @SerializedName("taskListId")
    val taskListId: String,
    @SerializedName("childId")
    val childId: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("category")
    val category: String,
    @SerializedName("priority")
    val priority: Int = 1,
    @SerializedName("estimatedDuration")
    val estimatedDuration: Int? = null,
    @SerializedName("isCompleted")
    val isCompleted: Boolean = false,
    @SerializedName("completedAt")
    val completedAt: Long? = null, // timestamp
    @SerializedName("createdAt")
    val createdAt: Long, // timestamp
    @SerializedName("updatedAt")
    val updatedAt: Long // timestamp
)

// Alarm export model
data class AlarmExport(
    @SerializedName("id")
    val id: String,
    @SerializedName("taskId")
    val taskId: String,
    @SerializedName("childId")
    val childId: String,
    @SerializedName("alarmType")
    val alarmType: String,
    @SerializedName("exactTime")
    val exactTime: Long? = null, // timestamp
    @SerializedName("startTime")
    val startTime: Long? = null, // timestamp
    @SerializedName("endTime")
    val endTime: Long? = null, // timestamp
    @SerializedName("repeatPattern")
    val repeatPattern: String? = null,
    @SerializedName("repeatDays")
    val repeatDays: String? = null,
    @SerializedName("soundUri")
    val soundUri: String? = null,
    @SerializedName("vibrationEnabled")
    val vibrationEnabled: Boolean = true,
    @SerializedName("isEnabled")
    val isEnabled: Boolean = true,
    @SerializedName("createdAt")
    val createdAt: Long, // timestamp
    @SerializedName("updatedAt")
    val updatedAt: Long // timestamp
)

// CalendarNote export model
data class CalendarNoteExport(
    @SerializedName("id")
    val id: String,
    @SerializedName("childId")
    val childId: String,
    @SerializedName("date")
    val date: Long, // timestamp
    @SerializedName("title")
    val title: String,
    @SerializedName("content")
    val content: String,
    @SerializedName("category")
    val category: String? = null,
    @SerializedName("isImportant")
    val isImportant: Boolean = false,
    @SerializedName("tags")
    val tags: String? = null,
    @SerializedName("createdAt")
    val createdAt: Long, // timestamp
    @SerializedName("updatedAt")
    val updatedAt: Long // timestamp
)

// Completion export model
data class CompletionExport(
    @SerializedName("id")
    val id: String,
    @SerializedName("taskId")
    val taskId: String,
    @SerializedName("childId")
    val childId: String,
    @SerializedName("completedAt")
    val completedAt: Long, // timestamp
    @SerializedName("duration")
    val duration: Int? = null,
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("rating")
    val rating: Int? = null,
    @SerializedName("completedBy")
    val completedBy: String? = null,
    @SerializedName("createdAt")
    val createdAt: Long // timestamp
)
