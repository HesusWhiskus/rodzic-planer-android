package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "completions")
data class Completion(
    @PrimaryKey
    val id: String,
    val taskId: String,
    val childId: String,
    val completedAt: Date,
    val duration: Int? = null, // actual duration in minutes
    val notes: String? = null,
    val rating: Int? = null, // 1-5 scale for difficulty/satisfaction
    val completedBy: String? = null, // parent identifier
    val createdAt: Date = Date()
)
