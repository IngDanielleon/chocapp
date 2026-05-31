package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCrashesScreen(
    onIncidentClick: (String) -> Unit,
    onEmergencyClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Choques", style = MaterialTheme.typography.headlineSmall) },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Summary Tab
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusFilterChip("Todos", true)
                StatusFilterChip("En Proceso", false)
                StatusFilterChip("Finalizados", false)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(listOf("1", "2", "3")) { id ->
                    IncidentListItem(
                        title = if (id == "1") "Choque simple - Calle 100" else "Rayón Parqueadero",
                        date = "24 Ago 2023 • Finalizado",
                        icon = Icons.Default.CarCrash,
                        iconBg = if (id == "1") MaterialTheme.colorScheme.error.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = if (id == "1") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        onClick = { onIncidentClick(id) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatusFilterChip(text: String, isSelected: Boolean) {
    FilterChip(
        selected = isSelected,
        onClick = { },
        label = { Text(text) },
        shape = MaterialTheme.shapes.medium
    )
}
