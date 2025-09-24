package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.domain.usecase.ChildUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChildProfileViewModel @Inject constructor(
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChildProfileUiState())
    val uiState: StateFlow<ChildProfileUiState> = _uiState.asStateFlow()

    init {
        loadChildren()
    }

    private fun loadChildren() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val children = childUseCase.getAllChildren()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    children = children
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Błąd ładowania profili: ${e.message}"
                )
            }
        }
    }

    fun selectChild(childId: String) {
        viewModelScope.launch {
            try {
                childUseCase.selectChild(childId)
                _uiState.value = _uiState.value.copy(
                    selectedChildId = childId
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd wyboru dziecka: ${e.message}"
                )
            }
        }
    }

    fun deleteChild(childId: String) {
        viewModelScope.launch {
            try {
                childUseCase.deleteChild(childId)
                loadChildren() // Refresh children list
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Błąd usuwania dziecka: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ChildProfileUiState(
    val isLoading: Boolean = false,
    val children: List<Child> = emptyList(),
    val selectedChildId: String? = null,
    val error: String? = null
)
