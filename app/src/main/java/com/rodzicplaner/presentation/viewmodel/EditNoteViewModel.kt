package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.CalendarNote
import com.rodzicplaner.domain.usecase.ChildUseCase
import com.rodzicplaner.domain.usecase.CalendarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class EditNoteViewModel @Inject constructor(
    private val calendarUseCase: CalendarUseCase,
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EditNoteUiState())
    val uiState: StateFlow<EditNoteUiState> = _uiState.asStateFlow()

    init {
        loadChildren()
    }

    private fun loadChildren() {
        viewModelScope.launch {
            childUseCase.getAllChildren().collect { children ->
                _uiState.value = _uiState.value.copy(children = children)
            }
        }
    }

    fun loadNote(noteId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val note = calendarUseCase.getNoteById(noteId)
                if (note != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        note = note,
                        title = note.title,
                        content = note.content ?: "",
                        selectedDate = note.date,
                        selectedChildId = note.childId,
                        selectedCategory = note.category,
                        isImportant = note.isImportant
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Notatka nie została znaleziona"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Błąd ładowania: ${e.message}"
                )
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            titleError = if (title.isBlank()) "Tytuł jest wymagany" else null
        )
    }

    fun updateContent(content: String) {
        _uiState.value = _uiState.value.copy(content = content)
    }

    fun updateSelectedDate(date: Date) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
    }

    fun updateSelectedChild(childId: String) {
        _uiState.value = _uiState.value.copy(selectedChildId = childId)
    }

    fun updateCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun updateIsImportant(isImportant: Boolean) {
        _uiState.value = _uiState.value.copy(isImportant = isImportant)
    }

    fun showDatePicker() {
        _uiState.value = _uiState.value.copy(showDatePicker = true)
    }

    fun hideDatePicker() {
        _uiState.value = _uiState.value.copy(showDatePicker = false)
    }

    fun updateNote() {
        val currentState = _uiState.value
        val note = currentState.note ?: return
        
        if (currentState.title.isBlank() || currentState.selectedChildId == null) {
            _uiState.value = currentState.copy(
                error = "Wypełnij wszystkie wymagane pola"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                val updatedNote = note.copy(
                    title = currentState.title,
                    content = currentState.content.takeIf { it.isNotBlank() },
                    date = currentState.selectedDate,
                    childId = currentState.selectedChildId!!,
                    category = currentState.selectedCategory,
                    isImportant = currentState.isImportant,
                    updatedAt = Date()
                )
                
                calendarUseCase.updateNote(updatedNote)
                _uiState.value = currentState.copy(
                    isLoading = false,
                    isUpdated = true
                )
            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    isLoading = false,
                    error = "Błąd aktualizacji: ${e.message}"
                )
            }
        }
    }

    fun deleteNote() {
        val note = _uiState.value.note ?: return
        
        viewModelScope.launch {
            try {
                calendarUseCase.deleteNote(note.id)
                _uiState.value = _uiState.value.copy(isDeleted = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd usuwania: ${e.message}"
                )
            }
        }
    }

    fun showDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = true)
    }

    fun hideDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(showDeleteConfirmation = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class EditNoteUiState(
    val note: CalendarNote? = null,
    val title: String = "",
    val content: String = "",
    val selectedDate: Date = Date(),
    val selectedChildId: String? = null,
    val selectedCategory: String = "Ogólne",
    val isImportant: Boolean = false,
    val children: List<com.rodzicplaner.data.database.entities.Child> = emptyList(),
    val categories: List<String> = listOf(
        "Ogólne", "Zdrowie", "Rozwój", "Zachowanie", "Wydarzenia", "Ważne"
    ),
    val showDatePicker: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val isLoading: Boolean = false,
    val isUpdated: Boolean = false,
    val isDeleted: Boolean = false,
    val titleError: String? = null,
    val error: String? = null
)
