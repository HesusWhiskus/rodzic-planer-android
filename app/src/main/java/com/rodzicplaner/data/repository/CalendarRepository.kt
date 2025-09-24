package com.rodzicplaner.data.repository

import com.rodzicplaner.data.database.dao.CalendarNoteDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.database.entities.CalendarNote
import com.rodzicplaner.data.database.entities.AuditLog
import kotlinx.coroutines.flow.Flow
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepository @Inject constructor(
    private val calendarNoteDao: CalendarNoteDao,
    private val auditLogDao: AuditLogDao
) {
    fun getNotesByChild(childId: String): Flow<List<CalendarNote>> = 
        calendarNoteDao.getNotesByChild(childId)

    fun getNotesByDate(date: Date): Flow<List<CalendarNote>> = 
        calendarNoteDao.getNotesByDate(date)

    fun getNotesByChildAndDate(childId: String, date: Date): Flow<List<CalendarNote>> = 
        calendarNoteDao.getNotesByChildAndDate(childId, date)

    suspend fun getNoteById(noteId: String): CalendarNote? = 
        calendarNoteDao.getNoteById(noteId)

    fun getNoteByIdFlow(noteId: String): Flow<CalendarNote?> = 
        calendarNoteDao.getNoteByIdFlow(noteId)

    fun getImportantNotes(): Flow<List<CalendarNote>> = 
        calendarNoteDao.getImportantNotes()

    fun getNotesByCategory(category: String): Flow<List<CalendarNote>> = 
        calendarNoteDao.getNotesByCategory(category)

    fun searchNotes(searchQuery: String): Flow<List<CalendarNote>> = 
        calendarNoteDao.searchNotes("%$searchQuery%")

    fun getNotesByDateRange(startDate: Date, endDate: Date): Flow<List<CalendarNote>> = 
        calendarNoteDao.getNotesByDateRange(startDate, endDate)

    suspend fun insertNote(note: CalendarNote, performedBy: String) {
        val now = Date()
        val noteWithTimestamps = note.copy(
            createdAt = now,
            updatedAt = now
        )
        
        calendarNoteDao.insertNote(noteWithTimestamps)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = note.childId,
                operation = "create",
                entityType = "note",
                entityId = note.id,
                newValues = "{\"title\":\"${note.title}\",\"date\":\"${note.date}\"}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun updateNote(note: CalendarNote, performedBy: String) {
        val now = Date()
        val updatedNote = note.copy(updatedAt = now)
        
        calendarNoteDao.updateNote(updatedNote)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = note.childId,
                operation = "update",
                entityType = "note",
                entityId = note.id,
                newValues = "{\"title\":\"${note.title}\",\"isImportant\":${note.isImportant}}",
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun softDeleteNote(noteId: String, performedBy: String) {
        val now = Date()
        calendarNoteDao.softDeleteNote(noteId, now)
        
        // Log audit
        auditLogDao.insertAuditLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                childId = "", // Will be filled from note
                operation = "delete",
                entityType = "note",
                entityId = noteId,
                performedBy = performedBy,
                performedAt = now
            )
        )
    }

    suspend fun getNotesCountForChild(childId: String): Int = 
        calendarNoteDao.getNotesCountForChild(childId)
}
