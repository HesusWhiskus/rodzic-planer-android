package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.domain.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadTodayTasks()
    }
    
    private fun loadTodayTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // TODO: Implement actual data loading from repository
            // For now, return empty list
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                todayTasks = emptyList()
            )
        }
    }
    
    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            // TODO: Implement task completion toggle
        }
    }
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val todayTasks: List<Task> = emptyList()
)