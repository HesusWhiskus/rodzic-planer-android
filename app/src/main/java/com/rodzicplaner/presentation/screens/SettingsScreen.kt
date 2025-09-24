package com.rodzicplaner.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rodzicplaner.presentation.viewmodel.SettingsViewModel

// @OptIn(ExperimentalMaterial3Api::class) - nie potrzebne dla Material2
@Composable
fun SettingsScreen(
    onNavigateToSync: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ustawienia") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App info
            item {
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
                            text = "Rodzic Planer",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Wersja 1.0.0",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aplikacja do zarządzania harmonogramem dzieci",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Settings sections
            val settingsSections = listOf(
                SettingsSection(
                    title = "Powiadomienia",
                    items = listOf(
                        SettingsItem(
                            title = "Alarmy zadań",
                            subtitle = "Powiadomienia o zadaniach",
                            icon = Icons.Default.Notifications,
                            onClick = { /* TODO: Navigate to notification settings */ }
                        ),
                        SettingsItem(
                            title = "Dźwięki",
                            subtitle = "Dźwięki alarmów",
                            icon = Icons.Default.VolumeUp,
                            onClick = { /* TODO: Navigate to sound settings */ }
                        )
                    )
                ),
                SettingsSection(
                    title = "Dane",
                    items = listOf(
                        SettingsItem(
                            title = "Eksport danych",
                            subtitle = "Zapisz dane do pliku",
                            icon = Icons.Default.Download,
                            onClick = { viewModel.exportData() }
                        ),
                        SettingsItem(
                            title = "Import danych",
                            subtitle = "Wczytaj dane z pliku",
                            icon = Icons.Default.Upload,
                            onClick = { viewModel.importData() }
                        ),
                        SettingsItem(
                            title = "Synchronizacja",
                            subtitle = "Synchronizuj między urządzeniami",
                            icon = Icons.Default.Sync,
                            onClick = onNavigateToSync
                        )
                    )
                ),
                SettingsSection(
                    title = "Bezpieczeństwo",
                    items = listOf(
                        SettingsItem(
                            title = "Uwierzytelnianie",
                            subtitle = "Biometryczne logowanie",
                            icon = Icons.Default.Fingerprint,
                            onClick = { /* TODO: Navigate to auth settings */ }
                        ),
                        SettingsItem(
                            title = "Szyfrowanie",
                            subtitle = "Ustawienia szyfrowania",
                            icon = Icons.Default.Security,
                            onClick = { /* TODO: Navigate to encryption settings */ }
                        )
                    )
                ),
                SettingsSection(
                    title = "Aplikacja",
                    items = listOf(
                        SettingsItem(
                            title = "Język",
                            subtitle = "Polski",
                            icon = Icons.Default.Language,
                            onClick = { /* TODO: Navigate to language settings */ }
                        ),
                        SettingsItem(
                            title = "Motyw",
                            subtitle = "System",
                            icon = Icons.Default.Palette,
                            onClick = { /* TODO: Navigate to theme settings */ }
                        ),
                        SettingsItem(
                            title = "O aplikacji",
                            subtitle = "Informacje i licencje",
                            icon = Icons.Default.Info,
                            onClick = { /* TODO: Navigate to about */ }
                        )
                    )
                )
            )

            settingsSections.forEach { section ->
                item {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(section.items) { item ->
                    SettingsItemCard(
                        item = item
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Export/Import status
            if (uiState.exportResult != null || uiState.importResult != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (uiState.exportResult?.success == true || uiState.importResult?.success == true)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = if (uiState.exportResult != null) "Eksport" else "Import",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.exportResult?.message ?: uiState.importResult?.message ?: "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsItemCard(
    item: SettingsItem
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                if (item.subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Przejdź",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class SettingsSection(
    val title: String,
    val items: List<SettingsItem>
)

data class SettingsItem(
    val title: String,
    val subtitle: String = "",
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit
)
