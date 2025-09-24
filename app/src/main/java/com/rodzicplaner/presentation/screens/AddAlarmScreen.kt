package com.rodzicplaner.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rodzicplaner.presentation.viewmodel.AddAlarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAlarmScreen(
    taskId: String,
    onNavigateBack: () -> Unit,
    viewModel: AddAlarmViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(taskId) {
        viewModel.loadTask(taskId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dodaj alarm") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Wstecz")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Nowy alarm",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ustaw alarm dla zadania: ${uiState.task?.title ?: "..."}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Alarm type selection
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Typ alarmu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            onClick = { viewModel.updateAlarmType("specific_time") },
                            label = { Text("O określonej godzinie") },
                            selected = uiState.alarmType == "specific_time"
                        )
                        FilterChip(
                            onClick = { viewModel.updateAlarmType("time_range") },
                            label = { Text("W przedziale czasowym") },
                            selected = uiState.alarmType == "time_range"
                        )
                        FilterChip(
                            onClick = { viewModel.updateAlarmType("no_time") },
                            label = { Text("Bez określonego czasu") },
                            selected = uiState.alarmType == "no_time"
                        )
                    }
                }
            }

            // Time selection based on alarm type
            when (uiState.alarmType) {
                "specific_time" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Czas alarmu",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.selectedTime,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.showTimePicker() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Wybierz czas")
                            }
                        }
                    }
                }
                "time_range" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Przedział czasowy",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Od: ${uiState.startTime}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Do: ${uiState.endTime}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.showStartTimePicker() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Czas startu")
                                }
                                Button(
                                    onClick = { viewModel.showEndTimePicker() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Czas końca")
                                }
                            }
                        }
                    }
                }
            }

            // Recurring options
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Powtarzanie",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            onClick = { viewModel.updateIsRecurring(false) },
                            label = { Text("Jednorazowy") },
                            selected = !uiState.isRecurring
                        )
                        FilterChip(
                            onClick = { viewModel.updateIsRecurring(true) },
                            label = { Text("Powtarzający się") },
                            selected = uiState.isRecurring
                        )
                    }
                    if (uiState.isRecurring) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Alarm będzie powtarzany codziennie",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Sound selection
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Dźwięk alarmu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.soundOptions) { sound ->
                            FilterChip(
                                onClick = { viewModel.updateSound(sound) },
                                label = { Text(sound) },
                                selected = uiState.selectedSound == sound
                            )
                        }
                    }
                }
            }

            // Error message
            if (uiState.error != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = uiState.error,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Anuluj")
                }
                Button(
                    onClick = { viewModel.saveAlarm() },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isLoading && uiState.task != null
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text("Zapisz")
                    }
                }
            }
        }
    }

    // Time picker dialogs
    if (uiState.showTimePicker) {
        TimePickerDialog(
            onTimeSelected = { time ->
                viewModel.updateSelectedTime(time)
                viewModel.hideTimePicker()
            },
            onDismiss = { viewModel.hideTimePicker() }
        )
    }

    if (uiState.showStartTimePicker) {
        TimePickerDialog(
            onTimeSelected = { time ->
                viewModel.updateStartTime(time)
                viewModel.hideStartTimePicker()
            },
            onDismiss = { viewModel.hideStartTimePicker() }
        )
    }

    if (uiState.showEndTimePicker) {
        TimePickerDialog(
            onTimeSelected = { time ->
                viewModel.updateEndTime(time)
                viewModel.hideEndTimePicker()
            },
            onDismiss = { viewModel.hideEndTimePicker() }
        )
    }
}

@Composable
fun TimePickerDialog(
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // TODO: Implement time picker dialog
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wybierz czas") },
        text = { Text("Time picker będzie zaimplementowany w następnej wersji") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}
