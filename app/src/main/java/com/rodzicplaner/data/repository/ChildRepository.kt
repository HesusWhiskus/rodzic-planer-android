package com.rodzicplaner.data.repository

import com.rodzicplaner.data.database.dao.ChildDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.data.database.entities.AuditLog
import kotlinx.coroutines.flow.Flow
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChildRepository @Inject constructor(
    private val childDao: ChildDao,
    private val auditLogDao: AuditLogDao
) {
    fun getAllActiveChildren(): Flow<List<Child>> = childDao.getAllActiveChildren()

    suspend fun getChildById(childId: String): Child? = childDao.getChildById(childId)

    fun getChildByIdFlow(childId: String): Flow<Child?> = childDao.getChildByIdFlow(childId)

    suspend fun insertChild(child: Child, performedBy: String) {
        val now = Date()
        val childWithTimestamps = child.copy(
            createdAt = now,
            updatedAt = now
        )
        
        childDao.insertChild(childWithTimestamps)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = child.id,
                operation = "create",
                entityType = "child",
                entityId = child.id,
                newValues = "{\"name\":\"${child.name}\",\"birthDate\":\"${child.birthDate}\"}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun updateChild(child: Child, performedBy: String) {
        val now = Date()
        val updatedChild = child.copy(updatedAt = now)
        
        childDao.updateChild(updatedChild)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = child.id,
                operation = "update",
                entityType = "child",
                entityId = child.id,
                newValues = "{\"name\":\"${child.name}\",\"updatedAt\":\"${now}\"}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun softDeleteChild(childId: String, performedBy: String) {
        val now = Date()
        childDao.softDeleteChild(childId, now.time)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = childId,
                operation = "delete",
                entityType = "child",
                entityId = childId,
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun hardDeleteChild(childId: String, performedBy: String) {
        childDao.hardDeleteChild(childId)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = childId,
                operation = "hard_delete",
                entityType = "child",
                entityId = childId,
                performedBy = performedBy,
                performedAt = Date()
            )
        )
    }

    suspend fun getActiveChildrenCount(): Int = childDao.getActiveChildrenCount()

    fun searchChildren(searchQuery: String): Flow<List<Child>> = 
        childDao.searchChildren("%$searchQuery%")
}
