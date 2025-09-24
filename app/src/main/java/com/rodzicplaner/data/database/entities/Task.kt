package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey
    val id: String,
    val taskListId: String,
    val childId: String,
    val title: String,
    val description: String? = null,
    val category: String, // "meal", "sleep", "play", "learning"
    val priority: Int = 1, // 1-5 scale
    val estimatedDuration: Int? = null, // in minutes
    val isCompleted: Boolean = false,
    val completedAt: Date? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isActive: Boolean = true
)
