package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.domain.usecase.TaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskUseCase: TaskUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val tasks = taskUseCase.getAllTasks()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tasks = tasks
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Błąd ładowania zadań: ${e.message}"
                )
            }
        }
    }

    fun setFilter(filter: String) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
        loadTasks()
    }

    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            try {
                taskUseCase.toggleTaskCompletion(taskId)
                loadTasks() // Refresh tasks
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd aktualizacji zadania: ${e.message}"
                )
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            try {
                taskUseCase.deleteTask(taskId)
                loadTasks() // Refresh tasks
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd usuwania zadania: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class TaskListUiState(
    val isLoading: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val selectedFilter: String = "all",
    val error: String? = null
)
