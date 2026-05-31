package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class MaintenanceRecord(
    val date: String,
    val type: String,
    val cost: String,
    val workshop: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceHistoryScreen(
    onBack: () -> Unit
) {
    val history = listOf(
        MaintenanceRecord("12 Oct 2025", "Cambio de Aceite", "$150.000", "Taller Central"),
        MaintenanceRecord("05 Jul 2025", "Revisión Frenos", "$220.000", "Frenos Bogotá"),
        MaintenanceRecord("10 Ene 2025", "Sincronización", "$450.000", "AutoExpress")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Mantenimiento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("<")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(history) { record ->
                MaintenanceItem(record)
            }
        }
    }
}

@Composable
fun MaintenanceItem(record: MaintenanceRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = record.type, style = MaterialTheme.typography.titleMedium)
                Text(text = record.cost, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            }
            Text(text = record.date, style = MaterialTheme.typography.bodyMedium)
            Text(text = "Taller: ${record.workshop}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
