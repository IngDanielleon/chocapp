package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onReportClick: () -> Unit
) {
    val vehicles by viewModel.vehicles.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("ChocApp Dashboard") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onReportClick) {
                Text("Reportar", modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Mis Vehículos",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                items(vehicles) { vehicle ->
                    VehicleItem(vehicle = vehicle)
                }
            }
        }
    }
}

@Composable
fun VehicleItem(vehicle: Vehicle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = vehicle.plate, style = MaterialTheme.typography.titleLarge)
            Text(text = "${vehicle.brand} ${vehicle.model} (${vehicle.year})")
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Seguro: ${vehicle.insuranceStatus}",
                color = when (vehicle.insuranceStatus.name) {
                    "VIGENTE" -> androidx.compose.ui.graphics.Color.Green
                    "VENCE_PRONTO" -> androidx.compose.ui.graphics.Color.Yellow
                    else -> androidx.compose.ui.graphics.Color.Red
                }
            )
        }
    }
}
