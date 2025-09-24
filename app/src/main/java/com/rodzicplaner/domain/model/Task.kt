package com.rodzicplaner.domain.model

import java.util.Date

data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val childId: String,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isRecurring: Boolean = false,
    val alarmTime: Date? = null,
    val sound: String? = null,
    val isActive: Boolean = true
)
