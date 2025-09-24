package com.rodzicplaner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodzicplaner.domain.usecase.SyncUseCase
import com.rodzicplaner.data.database.entities.SyncLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val syncUseCase: SyncUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    val syncLogs: StateFlow<List<SyncLog>> = syncUseCase.getSyncLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun exportAllData(exportedBy: String, deviceId: String, saveToFile: Boolean = true) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val result = syncUseCase.exportAllData(exportedBy, deviceId, saveToFile)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportResult = result,
                    error = if (!result.success) result.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Export failed: ${e.message}"
                )
            }
        }
    }

    fun exportChildData(childId: String, exportedBy: String, deviceId: String, saveToFile: Boolean = true) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val result = syncUseCase.exportChildData(childId, exportedBy, deviceId, saveToFile)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportResult = result,
                    error = if (!result.success) result.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Child export failed: ${e.message}"
                )
            }
        }
    }

    fun importDataFromFile(filePath: String, importedBy: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val result = syncUseCase.importDataFromFile(filePath, importedBy)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    importResult = result,
                    error = if (!result.success) result.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Import failed: ${e.message}"
                )
            }
        }
    }

    fun importDataFromJson(json: String, importedBy: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val result = syncUseCase.importDataFromJson(json, importedBy)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    importResult = result,
                    error = if (!result.success) result.message else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Import failed: ${e.message}"
                )
            }
        }
    }

    fun getExportFiles() {
        viewModelScope.launch {
            val files = syncUseCase.getExportFiles()
            _uiState.value = _uiState.value.copy(exportFiles = files)
        }
    }

    fun deleteExportFile(filename: String) {
        viewModelScope.launch {
            val success = syncUseCase.deleteExportFile(filename)
            if (success) {
                getExportFiles() // Refresh list
            }
        }
    }

    fun cleanupOldSyncLogs(daysToKeep: Int = 30) {
        viewModelScope.launch {
            syncUseCase.cleanupOldSyncLogs(daysToKeep)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearResults() {
        _uiState.value = _uiState.value.copy(
            exportResult = null,
            importResult = null
        )
    }
}

data class SyncUiState(
    val isLoading: Boolean = false,
    val exportResult: SyncUseCase.ExportResult? = null,
    val importResult: SyncUseCase.ImportResult? = null,
    val exportFiles: List<String> = emptyList(),
    val error: String? = null
)
