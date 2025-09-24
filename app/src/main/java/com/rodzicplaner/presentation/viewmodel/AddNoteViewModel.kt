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
class AddNoteViewModel @Inject constructor(
    private val calendarUseCase: CalendarUseCase,
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddNoteUiState())
    val uiState: StateFlow<AddNoteUiState> = _uiState.asStateFlow()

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

    fun saveNote() {
        val currentState = _uiState.value
        if (currentState.title.isBlank() || currentState.selectedChildId == null) {
            _uiState.value = currentState.copy(
                error = "Wypełnij wszystkie wymagane pola"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                val note = CalendarNote(
                    id = UUID.randomUUID().toString(),
                    title = currentState.title,
                    content = currentState.content.takeIf { it.isNotBlank() },
                    date = currentState.selectedDate,
                    childId = currentState.selectedChildId!!,
                    category = currentState.selectedCategory,
                    isImportant = currentState.isImportant,
                    createdAt = Date(),
                    updatedAt = Date()
                )
                
                calendarUseCase.insertNote(note)
                _uiState.value = currentState.copy(
                    isLoading = false,
                    isSaved = true
                )
            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    isLoading = false,
                    error = "Błąd zapisywania: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class AddNoteUiState(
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
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val titleError: String? = null,
    val error: String? = null
)
