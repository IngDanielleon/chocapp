package com.unab.chocapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.model.insuranceStatus
import com.unab.chocapp.ui.components.ChocButton
import com.unab.chocapp.ui.components.IncidentListItem
import com.unab.chocapp.ui.components.StatusBadge
import com.unab.chocapp.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onReportClick: () -> Unit,
    onEmergencyClick: () -> Unit,
    onSeeAllDocuments: () -> Unit = {},
    onIncidentClick: (String) -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val vehicles = uiState.vehicles
    val isLoading = uiState.isLoading

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DashboardTopBar(onNotificationsClick)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onReportClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir")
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
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Header Space
                item { Spacer(modifier = Modifier.height(8.dp)) }

                // Panic Button Section
                item {
                    PanicButtonSection(onEmergencyClick)
                }

                // Document Status Section
                item {
                    DocumentStatusSection(onSeeAllDocuments)
                }

                // Maintenance Section
                item {
                    MaintenanceSection()
                }

                // Recent Incidents Section
                item {
                    RecentIncidentsSection(onIncidentClick)
                }
                
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopBar(onNotificationsClick: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                // Profile Picture
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDVRX-gK7qKHIEyqRVBGysWENmzfuFYKx-KT4Lzpjrs6aGcbjyhHTOKmJKTxGOYOT2yDvznbdh0xPEqfRlDHKecgs6dLN0d5xad29sfSZAArAkaPee2u_DVrQ-MDbZoClw6SmLtmodevpQPd5OTluK4RgqyvoqFFPoL7LBfr0-KBuTVYWBxfp4Ws7XMKlL6Wl0b_crxHd4EFD-wxxbH12QoZagEKRRHxccVUECwSXi5Akx31Ek-e-IShrwbZUXiVxCC-e7pxjMfGIU",
                    contentDescription = "Profile",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Hola,",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Alejandro",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onNotificationsClick) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun PanicButtonSection(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Glow Effect
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
            )
            
            Button(
                onClick = onClick,
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    Icons.Default.Emergency,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "BOTÓN DE PÁNICO",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Presiona si tuviste un accidente",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun DocumentStatusSection(onSeeAll: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Estado de tus documentos", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onSeeAll) {
                Text("Ver todo", color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            item { DocumentCard("SOAT", "Vence: 12 Nov 2024", "VIGENTE", Color(0xFF27AE60)) }
            item { DocumentCard("Tecnomecánica", "Vence: 15 Oct 2023", "Vence pronto", Color(0xFFF5A623)) }
            item { DocumentCard("Licencia", "Vence: 05 Ene 2028", "VIGENTE", Color(0xFF27AE60)) }
        }
    }
}

@Composable
fun DocumentCard(title: String, date: String, status: String, accentColor: Color) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box {
            // Left Accent border
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(accentColor).align(Alignment.CenterStart))
            
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = status.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(text = date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun MaintenanceSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(text = "Mantenimiento", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MaintenanceGridItem(Modifier.weight(1f), Icons.Default.TireRepair, "Llantas", "Revisar presión")
                MaintenanceGridItem(Modifier.weight(1f), Icons.Default.BatteryChargingFull, "Batería", "85% Salud")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MaintenanceGridItem(Modifier.weight(1f), Icons.Default.SettingsSuggest, "Servicio", "En 2.500 km")
                MaintenanceGridItem(Modifier.weight(1f), Icons.Default.OilBarrel, "Aceite", "Nivel Óptimo")
            }
        }
    }
}

@Composable
fun MaintenanceGridItem(modifier: Modifier, icon: ImageVector, title: String, subtitle: String) {
    Card(
        modifier = modifier.height(120.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
    }
}

@Composable
fun RecentIncidentsSection(onIncidentClick: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(text = "Incidentes recientes", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            IncidentListItem("Choque simple - Calle 100", "24 Ago 2023 • Finalizado", Icons.Default.CarCrash, MaterialTheme.colorScheme.error.copy(alpha = 0.1f), MaterialTheme.colorScheme.error, onClick = { onIncidentClick("1") })
            IncidentListItem("Rayón parqueadero", "10 Jun 2023 • Reportado", Icons.Default.MinorCrash, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.secondary, onClick = { onIncidentClick("2") })
        }
    }
}

@Composable
fun VehicleItem(vehicle: Vehicle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = vehicle.plate,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusBadge(status = vehicle.insuranceStatus.name)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${vehicle.brand} ${vehicle.model}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Modelo: ${vehicle.year} • Color: ${vehicle.color}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
