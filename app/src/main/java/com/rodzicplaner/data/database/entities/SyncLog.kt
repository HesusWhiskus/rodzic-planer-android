package com.rodzicplaner.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "sync_logs")
data class SyncLog(
    @PrimaryKey
    val id: String,
    val operation: String, // "export", "import", "sync"
    val entityType: String, // "child", "task", "tasklist"
    val entityId: String,
    val status: String, // "success", "failed", "pending"
    val errorMessage: String? = null,
    val performedBy: String, // parent identifier
    val performedAt: Date = Date(),
    val dataSize: Long? = null // in bytes
)
