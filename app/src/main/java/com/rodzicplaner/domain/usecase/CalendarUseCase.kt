package com.rodzicplaner.domain.usecase

import com.rodzicplaner.data.database.entities.CalendarNote
import com.rodzicplaner.data.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarUseCase @Inject constructor(
    private val calendarRepository: CalendarRepository
) {
    fun getNotesByChild(childId: String): Flow<List<CalendarNote>> = 
        calendarRepository.getNotesByChild(childId)

    fun getNotesByDate(date: Date): Flow<List<CalendarNote>> = 
        calendarRepository.getNotesByDate(date)

    fun getNotesByChildAndDate(childId: String, date: Date): Flow<List<CalendarNote>> = 
        calendarRepository.getNotesByChildAndDate(childId, date)

    suspend fun getNoteById(noteId: String): CalendarNote? = 
        calendarRepository.getNoteById(noteId)

    fun getNoteByIdFlow(noteId: String): Flow<CalendarNote?> = 
        calendarRepository.getNoteByIdFlow(noteId)

    fun getImportantNotes(): Flow<List<CalendarNote>> = 
        calendarRepository.getImportantNotes()

    fun getNotesByCategory(category: String): Flow<List<CalendarNote>> = 
        calendarRepository.getNotesByCategory(category)

    fun searchNotes(searchQuery: String): Flow<List<CalendarNote>> = 
        calendarRepository.searchNotes(searchQuery)

    fun getNotesByDateRange(startDate: Date, endDate: Date): Flow<List<CalendarNote>> = 
        calendarRepository.getNotesByDateRange(startDate, endDate)

    suspend fun insertNote(note: CalendarNote, performedBy: String = "user") {
        calendarRepository.insertNote(note, performedBy)
    }

    suspend fun updateNote(note: CalendarNote, performedBy: String = "user") {
        calendarRepository.updateNote(note, performedBy)
    }

    suspend fun deleteNote(noteId: String, performedBy: String = "user") {
        calendarRepository.softDeleteNote(noteId, performedBy)
    }

    suspend fun getNotesCountForChild(childId: String): Int = 
        calendarRepository.getNotesCountForChild(childId)
}
