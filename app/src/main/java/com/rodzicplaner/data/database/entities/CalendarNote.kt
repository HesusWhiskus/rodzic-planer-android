package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "calendar_notes")
data class CalendarNote(
    @PrimaryKey
    val id: String,
    val childId: String,
    val date: Date,
    val title: String,
    val content: String,
    val category: String? = null,
    val isImportant: Boolean = false,
    val tags: String? = null, // JSON array of tags
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isActive: Boolean = true
)
