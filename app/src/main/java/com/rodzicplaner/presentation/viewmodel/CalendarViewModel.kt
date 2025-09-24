package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.CalendarNote
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.domain.usecase.CalendarUseCase
import com.rodzicplaner.domain.usecase.TaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val taskUseCase: TaskUseCase,
    private val calendarUseCase: CalendarUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("pl"))

    init {
        loadDataForDate(Date())
    }

    fun loadDataForDate(date: Date) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val tasks = taskUseCase.getTasksForDate(date)
                val notes = calendarUseCase.getNotesForDate(date)
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedDate = dateFormat.format(date),
                    tasksForDate = tasks,
                    notesForDate = notes
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Błąd ładowania danych: ${e.message}"
                )
            }
        }
    }

    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            try {
                taskUseCase.toggleTaskCompletion(taskId)
                // Refresh current date data
                val currentDate = _uiState.value.selectedDate
                val date = SimpleDateFormat("dd MMMM yyyy", Locale("pl")).parse(currentDate)
                if (date != null) {
                    loadDataForDate(date)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd aktualizacji zadania: ${e.message}"
                )
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            try {
                calendarUseCase.deleteNote(noteId)
                // Refresh current date data
                val currentDate = _uiState.value.selectedDate
                val date = SimpleDateFormat("dd MMMM yyyy", Locale("pl")).parse(currentDate)
                if (date != null) {
                    loadDataForDate(date)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd usuwania notatki: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class CalendarUiState(
    val isLoading: Boolean = false,
    val selectedDate: String = "",
    val tasksForDate: List<Task> = emptyList(),
    val notesForDate: List<CalendarNote> = emptyList(),
    val error: String? = null
)
