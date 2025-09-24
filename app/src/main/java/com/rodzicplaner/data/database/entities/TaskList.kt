package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "task_lists")
data class TaskList(
    @PrimaryKey
    val id: String,
    val childId: String,
    val name: String,
    val description: String? = null,
    val category: String, // "daily", "weekend", "special"
    val isTemplate: Boolean = false,
    val isShared: Boolean = false,
    val sharedBy: String? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isActive: Boolean = true
)
