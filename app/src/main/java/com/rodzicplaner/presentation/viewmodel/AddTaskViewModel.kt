package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.domain.usecase.ChildUseCase
import com.rodzicplaner.domain.usecase.TaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val taskUseCase: TaskUseCase,
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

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

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updateCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun updatePriority(priority: Int) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun updateSelectedChild(childId: String) {
        _uiState.value = _uiState.value.copy(selectedChildId = childId)
    }

    fun updateIsRecurring(isRecurring: Boolean) {
        _uiState.value = _uiState.value.copy(isRecurring = isRecurring)
    }

    fun saveTask() {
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
                val task = Task(
                    id = UUID.randomUUID().toString(),
                    title = currentState.title,
                    description = currentState.description.takeIf { it.isNotBlank() },
                    category = currentState.selectedCategory,
                    priority = currentState.priority,
                    childId = currentState.selectedChildId!!,
                    isRecurring = currentState.isRecurring,
                    isCompleted = false,
                    createdAt = Date(),
                    updatedAt = Date()
                )
                
                taskUseCase.insertTask(task)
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

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val selectedCategory: String = "Codzienne",
    val priority: Int = 2,
    val selectedChildId: String? = null,
    val isRecurring: Boolean = false,
    val children: List<com.rodzicplaner.data.database.entities.Child> = emptyList(),
    val categories: List<String> = listOf(
        "Posiłek", "Sen", "Zabawa", "Nauka", "Codzienne", "Weekendowe", "Specjalne"
    ),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val titleError: String? = null,
    val error: String? = null
)
