package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Incidente") },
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
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Choque Simple", style = MaterialTheme.typography.headlineMedium)
            Text(text = "Fecha: 24 May 2026", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Estado: Pendiente", color = MaterialTheme.colorScheme.primary)
            
            Divider()
            
            Text(text = "Descripción", style = MaterialTheme.typography.titleMedium)
            Text(text = "Colisión trasera en la Autopista Norte con Calle 100. Daños menores en el parachoques.")
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = "Fotos del Incidente", style = MaterialTheme.typography.titleMedium)
            // Placeholder for image gallery
            Box(modifier = Modifier.fillMaxWidth().height(200.dp).background(MaterialTheme.colorScheme.surfaceVariant))
        }
    }
}
