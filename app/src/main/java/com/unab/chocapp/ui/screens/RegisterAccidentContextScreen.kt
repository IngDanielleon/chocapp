package com.unab.chocapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.unab.chocapp.ui.components.ChocButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterAccidentContextScreen(
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var description by remember { mutableStateOf("") }
    var selectedWeather by remember { mutableStateOf("Lluvioso") }
    var selectedRoadState by remember { mutableStateOf("Buen estado") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Paso 1 de 4", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Help, contentDescription = "Ayuda", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().shadow(elevation = 20.dp, spotColor = Color.Black.copy(alpha = 0.05f)),
                color = Color.White
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                    Button(
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth().height(56.dp).shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Siguiente", style = MaterialTheme.typography.labelLarge)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Title Section
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "Ubicación y Contexto",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Confirma dónde y cómo ocurrió el incidente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // Map Card
            Card(
                modifier = Modifier.fillMaxWidth().shadow(elevation = 12.dp, shape = RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                        AsyncImage(
                            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCc_qToMZu2Aur1b2w-unW_cHQJSUDLgI-Nz5YATww7Sf022JQKRU9lXpM5F3Fl-AQ3Uz3xC7c6C2YH8au1oygCt5vJ-LOrL5pFZ04phRkloVO_9jZQx3RJ7oCITG8PIBhekplwlgPDQDk2SBS8AEqQzPyPDMZ60D_hBtw7sF9w3w7H6x3I9PK2VnD6NrLHhbg6tYtoAN0c6Norbm-5-cfkFLVRRbK2iaRTirAIZYerWUhZtU4YretL1KC2N_2rzfcaVxIfk3JrrN0",
                            contentDescription = "Mapa",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Marker
                        Box(
                            modifier = Modifier.align(Alignment.Center).size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape).border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(modifier = Modifier.size(10.dp).background(Color.White, CircleShape))
                        }
                    }
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
                        Column {
                            Text(text = "Dirección actual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(text = "Calle 100 #15-30", style = MaterialTheme.typography.headlineSmall)
                            Text(text = "Bogotá, Colombia", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            // Date & Time
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ContextInfoCard(Modifier.weight(1f), "Fecha", "24 Oct, 2023", Icons.Default.CalendarToday)
                ContextInfoCard(Modifier.weight(1f), "Hora", "14:35 PM", Icons.Default.Schedule)
            }

            // Chips Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = "Clima predominante", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContextChip(
                        text = "Soleado",
                        icon = Icons.Default.Sunny,
                        isSelected = selectedWeather == "Soleado",
                        onClick = { selectedWeather = "Soleado" }
                    )
                    ContextChip(
                        text = "Lluvioso",
                        icon = Icons.Default.Rainy,
                        isSelected = selectedWeather == "Lluvioso",
                        onClick = { selectedWeather = "Lluvioso" }
                    )
                }
                
                Text(text = "Estado de la vía", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ContextChip(
                        text = "Buen estado",
                        isSelected = selectedRoadState == "Buen estado",
                        onClick = { selectedRoadState = "Buen estado" }
                    )
                    ContextChip(
                        text = "Húmedo",
                        isSelected = selectedRoadState == "Húmedo",
                        onClick = { selectedRoadState = "Húmedo" }
                    )
                    ContextChip(
                        text = "Huecos",
                        isSelected = selectedRoadState == "Huecos",
                        onClick = { selectedRoadState = "Huecos" }
                    )
                }
            }

            // Description
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "¿Qué pasó?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Describe brevemente el incidente...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dictar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ContextInfoCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Card(
        modifier = modifier.shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Box {
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(MaterialTheme.colorScheme.primary).align(Alignment.CenterStart))
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Text(text = value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ContextChip(text: String, icon: ImageVector? = null, isSelected: Boolean, onClick: () -> Unit) {
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f) else Color.White
    val contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val borderSize = if (isSelected) 2.dp else 1.dp

    Surface(
        onClick = onClick,
        modifier = Modifier.height(56.dp).shadow(if (isSelected) 4.dp else 0.dp, CircleShape),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(borderSize, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = contentColor)
        }
    }
}
