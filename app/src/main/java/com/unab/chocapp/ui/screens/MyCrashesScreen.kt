package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.MinorCrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.unab.chocapp.domain.model.IncidentStatus
import com.unab.chocapp.ui.components.IncidentListItem
import com.unab.chocapp.ui.viewmodel.IncidentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCrashesScreen(
    incidentViewModel: IncidentViewModel,
    onIncidentClick: (String) -> Unit,
    onEmergencyClick: () -> Unit
) {
    val uiState by incidentViewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf<String?>(null) }

    // Recargar cuando cambie el filtro
    LaunchedEffect(selectedFilter) {
        incidentViewModel.loadIncidents(selectedFilter)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Choques", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { }) { Icon(Icons.Default.Search, "Buscar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Chips de filtro
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusFilterChip("Todos",      null,                            selectedFilter)            { selectedFilter = null }
                StatusFilterChip("Borrador",   IncidentStatus.BORRADOR.name,   selectedFilter)            { selectedFilter = IncidentStatus.BORRADOR.name }
                StatusFilterChip("Reportados", IncidentStatus.REPORTADO.name,  selectedFilter)            { selectedFilter = IncidentStatus.REPORTADO.name }
                StatusFilterChip("Finalizados",IncidentStatus.FINALIZADO.name, selectedFilter)            { selectedFilter = IncidentStatus.FINALIZADO.name }
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                return@Scaffold
            }

            if (uiState.incidents.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CarCrash, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.outline)
                        Text("No tienes incidentes registrados", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                return@Scaffold
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.incidents, key = { it.id }) { incident ->
                    IncidentListItem(
                        title   = incident.title,
                        date    = "${incident.incidentDate} · ${incident.status.name}",
                        icon    = if (incident.status == IncidentStatus.FINALIZADO) Icons.Default.CarCrash else Icons.Default.MinorCrash,
                        iconBg  = if (incident.status == IncidentStatus.FINALIZADO)
                            MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = if (incident.status == IncidentStatus.FINALIZADO)
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.secondary,
                        onClick = { onIncidentClick(incident.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatusFilterChip(text: String, status: String?, selectedStatus: String?, onClick: () -> Unit) {
    FilterChip(
        selected = selectedStatus == status,
        onClick  = onClick,
        label    = { Text(text, style = MaterialTheme.typography.labelMedium) },
        shape    = MaterialTheme.shapes.medium,
        colors   = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor     = androidx.compose.ui.graphics.Color.White
        )
    )
}
