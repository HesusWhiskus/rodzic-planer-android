package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "alarms")
data class Alarm(
    @PrimaryKey
    val id: String,
    val taskId: String,
    val childId: String,
    val alarmType: String, // "exact_time", "time_range", "flexible"
    val exactTime: Date? = null,
    val startTime: Date? = null,
    val endTime: Date? = null,
    val repeatPattern: String? = null, // "daily", "weekly", "custom"
    val repeatDays: String? = null, // JSON array of days
    val soundUri: String? = null,
    val vibrationEnabled: Boolean = true,
    val isEnabled: Boolean = true,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)
