package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.data.database.entities.Alarm
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.domain.usecase.TaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AddAlarmViewModel @Inject constructor(
    private val taskUseCase: TaskUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddAlarmUiState())
    val uiState: StateFlow<AddAlarmUiState> = _uiState.asStateFlow()

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val task = taskUseCase.getTaskById(taskId)
                if (task != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        task = task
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

    fun updateAlarmType(type: String) {
        _uiState.value = _uiState.value.copy(alarmType = type)
    }

    fun updateSelectedTime(time: String) {
        _uiState.value = _uiState.value.copy(selectedTime = time)
    }

    fun updateStartTime(time: String) {
        _uiState.value = _uiState.value.copy(startTime = time)
    }

    fun updateEndTime(time: String) {
        _uiState.value = _uiState.value.copy(endTime = time)
    }

    fun updateIsRecurring(isRecurring: Boolean) {
        _uiState.value = _uiState.value.copy(isRecurring = isRecurring)
    }

    fun updateSound(sound: String) {
        _uiState.value = _uiState.value.copy(selectedSound = sound)
    }

    fun showTimePicker() {
        _uiState.value = _uiState.value.copy(showTimePicker = true)
    }

    fun hideTimePicker() {
        _uiState.value = _uiState.value.copy(showTimePicker = false)
    }

    fun showStartTimePicker() {
        _uiState.value = _uiState.value.copy(showStartTimePicker = true)
    }

    fun hideStartTimePicker() {
        _uiState.value = _uiState.value.copy(showStartTimePicker = false)
    }

    fun showEndTimePicker() {
        _uiState.value = _uiState.value.copy(showEndTimePicker = true)
    }

    fun hideEndTimePicker() {
        _uiState.value = _uiState.value.copy(showEndTimePicker = false)
    }

    fun saveAlarm() {
        val currentState = _uiState.value
        val task = currentState.task ?: return

        if (currentState.alarmType == "specific_time" && currentState.selectedTime.isEmpty()) {
            _uiState.value = currentState.copy(
                error = "Wybierz czas alarmu"
            )
            return
        }

        if (currentState.alarmType == "time_range" && (currentState.startTime.isEmpty() || currentState.endTime.isEmpty())) {
            _uiState.value = currentState.copy(
                error = "Wybierz przedział czasowy"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                val alarm = Alarm(
                    id = UUID.randomUUID().toString(),
                    taskId = task.id,
                    alarmType = currentState.alarmType,
                    alarmTime = when (currentState.alarmType) {
                        "specific_time" -> parseTime(currentState.selectedTime)
                        "time_range" -> parseTime(currentState.startTime)
                        else -> Date()
                    },
                    startTime = if (currentState.alarmType == "time_range") parseTime(currentState.startTime) else null,
                    endTime = if (currentState.alarmType == "time_range") parseTime(currentState.endTime) else null,
                    isRecurring = currentState.isRecurring,
                    sound = currentState.selectedSound,
                    isActive = true,
                    createdAt = Date(),
                    updatedAt = Date()
                )
                
                // TODO: Save alarm to database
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

    private fun parseTime(timeString: String): Date {
        // Simple time parsing - in real implementation, use proper time parsing
        val calendar = Calendar.getInstance()
        val parts = timeString.split(":")
        if (parts.size == 2) {
            calendar.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            calendar.set(Calendar.MINUTE, parts[1].toInt())
            calendar.set(Calendar.SECOND, 0)
        }
        return calendar.time
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class AddAlarmUiState(
    val task: Task? = null,
    val alarmType: String = "specific_time",
    val selectedTime: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val isRecurring: Boolean = false,
    val selectedSound: String = "Domyślny",
    val soundOptions: List<String> = listOf(
        "Domyślny", "Dzwonek", "Melodia", "Wibracja", "Cichy"
    ),
    val showTimePicker: Boolean = false,
    val showStartTimePicker: Boolean = false,
    val showEndTimePicker: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)
