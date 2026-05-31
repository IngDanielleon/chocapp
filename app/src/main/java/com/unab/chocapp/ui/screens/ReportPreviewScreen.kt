package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.unab.chocapp.ui.components.ChocButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPreviewScreen(
    onBack: () -> Unit,
    onExportClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Previsualizar Reporte") },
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
                .padding(24.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(text = "REPORTE DE INCIDENTE", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Fecha: 24/05/2026")
                    Text(text = "Vehículo: ABC-123")
                    Text(text = "Ubicación: Bogotá, Colombia")
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(text = "Resumen de Daños", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Se evidencia impacto en zona frontal derecha...")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            ChocButton(
                text = "Exportar PDF",
                onClick = onExportClick
            )
        }
    }
}
