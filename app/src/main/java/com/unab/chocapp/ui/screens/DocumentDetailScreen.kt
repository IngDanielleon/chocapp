package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.unab.chocapp.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Documento") },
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
            Text(text = "SOAT", style = MaterialTheme.typography.headlineMedium)
            StatusBadge(status = "VIGENTE")
            
            Spacer(modifier = Modifier.height(16.dp))
            
            DocumentInfoRow("Aseguradora", "Seguros Bolívar")
            DocumentInfoRow("Vence el", "15 Dic 2026")
            DocumentInfoRow("Póliza #", "1029384756")
            DocumentInfoRow("Tomador", "Juan Pérez")
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(onClick = { /* Download PDF */ }, modifier = Modifier.fillMaxWidth()) {
                Text("Descargar PDF")
            }
        }
    }
}

@Composable
fun DocumentInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}
