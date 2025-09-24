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
class AddChildViewModel @Inject constructor(
    private val childUseCase: ChildUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddChildUiState())
    val uiState: StateFlow<AddChildUiState> = _uiState.asStateFlow()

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

    fun saveChild() {
        val currentState = _uiState.value
        if (currentState.name.isBlank() || currentState.birthDate == null) {
            _uiState.value = currentState.copy(
                error = "Wypełnij wszystkie wymagane pola"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                val child = Child(
                    id = UUID.randomUUID().toString(),
                    name = currentState.name,
                    birthDate = currentState.birthDate!!,
                    ageInMonths = currentState.ageInMonths,
                    ageInYears = currentState.ageInYears,
                    favoriteColor = currentState.favoriteColor.takeIf { it.isNotBlank() },
                    preferredLanguage = currentState.preferredLanguage
                )
                
                childUseCase.insertChild(child)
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

data class AddChildUiState(
    val name: String = "",
    val birthDate: Date? = null,
    val ageInYears: Int = 0,
    val ageInMonths: Int = 0,
    val preferredLanguage: String = "pl",
    val favoriteColor: String = "",
    val showDatePicker: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val nameError: String? = null,
    val error: String? = null
)
