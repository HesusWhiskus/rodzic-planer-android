package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.CalendarNote
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface CalendarNoteDao {
    @Query("SELECT * FROM calendar_notes WHERE childId = :childId AND isActive = 1 ORDER BY date DESC")
    fun getNotesByChild(childId: String): Flow<List<CalendarNote>>

    @Query("SELECT * FROM calendar_notes WHERE date = :date AND isActive = 1 ORDER BY createdAt DESC")
    fun getNotesByDate(date: Date): Flow<List<CalendarNote>>

    @Query("SELECT * FROM calendar_notes WHERE childId = :childId AND date = :date AND isActive = 1 ORDER BY createdAt DESC")
    fun getNotesByChildAndDate(childId: String, date: Date): Flow<List<CalendarNote>>

    @Query("SELECT * FROM calendar_notes WHERE id = :noteId AND isActive = 1")
    suspend fun getNoteById(noteId: String): CalendarNote?

    @Query("SELECT * FROM calendar_notes WHERE id = :noteId AND isActive = 1")
    fun getNoteByIdFlow(noteId: String): Flow<CalendarNote?>

    @Query("SELECT * FROM calendar_notes WHERE isImportant = 1 AND isActive = 1 ORDER BY date DESC")
    fun getImportantNotes(): Flow<List<CalendarNote>>

    @Query("SELECT * FROM calendar_notes WHERE category = :category AND isActive = 1 ORDER BY date DESC")
    fun getNotesByCategory(category: String): Flow<List<CalendarNote>>

    @Query("SELECT * FROM calendar_notes WHERE (title LIKE :searchQuery OR content LIKE :searchQuery) AND isActive = 1")
    fun searchNotes(searchQuery: String): Flow<List<CalendarNote>>

    @Query("SELECT * FROM calendar_notes WHERE date BETWEEN :startDate AND :endDate AND isActive = 1 ORDER BY date ASC")
    fun getNotesByDateRange(startDate: Date, endDate: Date): Flow<List<CalendarNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CalendarNote)

    @Update
    suspend fun updateNote(note: CalendarNote)

    @Query("UPDATE calendar_notes SET isActive = 0, updatedAt = :updatedAt WHERE id = :noteId")
    suspend fun softDeleteNote(noteId: String, updatedAt: Date)

    @Query("DELETE FROM calendar_notes WHERE id = :noteId")
    suspend fun hardDeleteNote(noteId: String)

    @Query("SELECT COUNT(*) FROM calendar_notes WHERE childId = :childId AND isActive = 1")
    suspend fun getNotesCountForChild(childId: String): Int

    @Query("SELECT * FROM calendar_notes WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllNotes(): Flow<List<CalendarNote>>
}
