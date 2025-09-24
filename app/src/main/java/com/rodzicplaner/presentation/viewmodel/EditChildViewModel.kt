package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.domain.usecase.ChildUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class EditChildViewModel @Inject constructor(
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EditChildUiState())
    val uiState: StateFlow<EditChildUiState> = _uiState.asStateFlow()

    fun loadChild(childId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val child = childUseCase.getChildById(childId)
                if (child != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        child = child,
                        name = child.name,
                        birthDate = child.birthDate,
                        ageInYears = child.ageInYears,
                        ageInMonths = child.ageInMonths,
                        preferredLanguage = child.preferredLanguage,
                        favoriteColor = child.favoriteColor ?: ""
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Dziecko nie zostało znalezione"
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

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            nameError = if (name.isBlank()) "Imię jest wymagane" else null
        )
    }

    fun updateBirthDate(date: Date) {
        val now = Calendar.getInstance()
        val birthCalendar = Calendar.getInstance().apply { time = date }
        
        val years = now.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)
        val months = now.get(Calendar.MONTH) - birthCalendar.get(Calendar.MONTH)
        val totalMonths = years * 12 + months
        
        _uiState.value = _uiState.value.copy(
            birthDate = date,
            ageInYears = years,
            ageInMonths = totalMonths
        )
    }

    fun updateLanguage(language: String) {
        _uiState.value = _uiState.value.copy(preferredLanguage = language)
    }

    fun updateFavoriteColor(color: String) {
        _uiState.value = _uiState.value.copy(favoriteColor = color)
    }

    fun showDatePicker() {
        _uiState.value = _uiState.value.copy(showDatePicker = true)
    }

    fun hideDatePicker() {
        _uiState.value = _uiState.value.copy(showDatePicker = false)
    }

    fun updateChild() {
        val currentState = _uiState.value
        val child = currentState.child ?: return
        
        if (currentState.name.isBlank()) {
            _uiState.value = currentState.copy(
                error = "Imię jest wymagane"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                val updatedChild = child.copy(
                    name = currentState.name,
                    birthDate = currentState.birthDate ?: child.birthDate,
                    ageInMonths = currentState.ageInMonths,
                    ageInYears = currentState.ageInYears,
                    favoriteColor = currentState.favoriteColor.takeIf { it.isNotBlank() },
                    preferredLanguage = currentState.preferredLanguage,
                    updatedAt = Date()
                )
                
                childUseCase.updateChild(updatedChild)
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

    fun deleteChild() {
        val child = _uiState.value.child ?: return
        
        viewModelScope.launch {
            try {
                childUseCase.deleteChild(child.id)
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

data class EditChildUiState(
    val child: Child? = null,
    val name: String = "",
    val birthDate: Date? = null,
    val ageInYears: Int = 0,
    val ageInMonths: Int = 0,
    val preferredLanguage: String = "pl",
    val favoriteColor: String = "",
    val showDatePicker: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val isLoading: Boolean = false,
    val isUpdated: Boolean = false,
    val isDeleted: Boolean = false,
    val nameError: String? = null,
    val error: String? = null
)
