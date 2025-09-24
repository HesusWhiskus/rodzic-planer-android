package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey
    val id: String,
    val childId: String,
    val operation: String, // "create", "read", "update", "delete", "export", "import"
    val entityType: String, // "child", "task", "tasklist", "alarm", "note"
    val entityId: String,
    val oldValues: String? = null, // JSON of old values
    val newValues: String? = null, // JSON of new values
    val performedBy: String, // parent identifier
    val performedAt: Date = Date(),
    val ipAddress: String? = null,
    val userAgent: String? = null
)
