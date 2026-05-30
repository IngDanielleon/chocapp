package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySupportScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Soporte de Emergencia") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("<")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EmergencyCard(title = "Llamar a Emergencias (123)", number = "123")
            EmergencyCard(title = "Grúa de Seguro", number = "018000...")
            EmergencyCard(title = "Asistencia Legal", number = "300...")
        }
    }
}

@Composable
fun EmergencyCard(title: String, number: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { /* Call number */ }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = number, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
