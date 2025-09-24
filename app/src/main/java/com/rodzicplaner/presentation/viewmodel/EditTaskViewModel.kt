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
class EditTaskViewModel @Inject constructor(
    private val taskUseCase: TaskUseCase,
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EditTaskUiState())
    val uiState: StateFlow<EditTaskUiState> = _uiState.asStateFlow()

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

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val task = taskUseCase.getTaskById(taskId)
                if (task != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        task = task,
                        title = task.title,
                        description = task.description ?: "",
                        selectedCategory = task.category,
                        priority = task.priority,
                        selectedChildId = task.childId,
                        isRecurring = task.isRecurring
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Zadanie nie zostało znalezione"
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

    fun updateTask() {
        val currentState = _uiState.value
        val task = currentState.task ?: return
        
        if (currentState.title.isBlank() || currentState.selectedChildId == null) {
            _uiState.value = currentState.copy(
                error = "Wypełnij wszystkie wymagane pola"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                val updatedTask = task.copy(
                    title = currentState.title,
                    description = currentState.description.takeIf { it.isNotBlank() },
                    category = currentState.selectedCategory,
                    priority = currentState.priority,
                    childId = currentState.selectedChildId!!,
                    isRecurring = currentState.isRecurring,
                    updatedAt = Date()
                )
                
                taskUseCase.updateTask(updatedTask)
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

    fun deleteTask() {
        val task = _uiState.value.task ?: return
        
        viewModelScope.launch {
            try {
                taskUseCase.deleteTask(task.id)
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

data class EditTaskUiState(
    val task: Task? = null,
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
    val showDeleteConfirmation: Boolean = false,
    val isLoading: Boolean = false,
    val isUpdated: Boolean = false,
    val isDeleted: Boolean = false,
    val titleError: String? = null,
    val error: String? = null
)
