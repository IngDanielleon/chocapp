package com.unab.chocapp.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.unab.chocapp.domain.model.RoadCondition
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.model.WeatherCondition
import com.unab.chocapp.ui.viewmodel.IncidentViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale


@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterAccidentContextScreen(
    incidentViewModel: IncidentViewModel,
    vehicles: List<Vehicle>,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val uiState by incidentViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedVehicleId by remember { mutableStateOf(uiState.draft.vehicleId.ifBlank { vehicles.firstOrNull()?.id ?: "" }) }
    var description       by remember { mutableStateOf(uiState.draft.description) }
    var selectedWeather   by remember { mutableStateOf(uiState.draft.weatherCondition) }
    var selectedRoadState by remember { mutableStateOf(uiState.draft.roadCondition) }
    // Fecha y hora se leen en el momento del tap para reflejar cuándo ocurrió el accidente
    val dateFormatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val displayDateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM, yyyy") }
    val displayTimeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    // ─── Estado de ubicación GPS ─────────────────────────────
    var locationAddress   by remember { mutableStateOf("Obteniendo ubicación...") }
    var latitude          by remember { mutableStateOf<Double?>(null) }
    var longitude         by remember { mutableStateOf<Double?>(null) }
    var locationLoading   by remember { mutableStateOf(true) }
    var locationPermGranted by remember { mutableStateOf<Boolean?>(null) }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Geocodifica una coordenada y actualiza el estado
    fun applyLocation(lat: Double, lon: Double) {
        latitude  = lat
        longitude = lon
        scope.launch(Dispatchers.IO) {
            val addr = runCatching {
                @Suppress("DEPRECATION")
                Geocoder(context, Locale("es", "CO"))
                    .getFromLocation(lat, lon, 1)
                    ?.firstOrNull()?.let { a ->
                        buildString {
                            a.thoroughfare?.let { append(it) }
                            a.subThoroughfare?.let { append(" #$it") }
                            a.locality?.let { append(", $it") }
                        }.ifBlank { "%.5f, %.5f".format(lat, lon) }
                    } ?: "%.5f, %.5f".format(lat, lon)
            }.getOrElse { "%.5f, %.5f".format(lat, lon) }
            withContext(Dispatchers.Main) {
                locationAddress = addr
                locationLoading = false
            }
        }
    }

    // Lanza lastLocation (display rápido) y getCurrentLocation(HIGH_ACCURACY) en paralelo.
    // La lectura fresca sobreescribe la caché cuando llega — funciona en emulador con geo fix.
    fun fetchLocation() {
        locationLoading = true

        // Mostrar última ubicación conocida de inmediato mientras espera la fresca
        fusedLocationClient.lastLocation
            .addOnSuccessListener { last ->
                if (last != null && latitude == null) {
                    applyLocation(last.latitude, last.longitude)
                }
            }

        // Siempre solicitar una lectura fresca de alta precisión
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { current ->
                if (current != null) {
                    applyLocation(current.latitude, current.longitude)
                } else if (latitude == null) {
                    locationAddress = "No se pudo obtener la ubicación"
                    locationLoading = false
                }
            }
            .addOnFailureListener {
                if (latitude == null) {
                    locationAddress = "Error al obtener la ubicación"
                    locationLoading = false
                }
            }
    }

    // Lanzador de permiso de ubicación
    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        locationPermGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                              perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    // Al abrir la pantalla: verificar permiso o solicitarlo
    LaunchedEffect(Unit) {
        val hasFine   = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            locationPermGranted = true
        } else {
            locationPermLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    // Cuando el permiso se resuelve, actuar
    LaunchedEffect(locationPermGranted) {
        when (locationPermGranted) {
            true  -> fetchLocation()
            false -> {
                locationAddress = "Sin permiso de ubicación"
                locationLoading = false
            }
            null  -> Unit
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Paso 1 de 4", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.Close, "Cerrar", tint = MaterialTheme.colorScheme.primary) }
                },
                actions = {
                    IconButton(onClick = { }) { Icon(Icons.Default.Help, "Ayuda", tint = MaterialTheme.colorScheme.primary) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().shadow(20.dp, spotColor = Color.Black.copy(alpha = 0.05f)),
                color = Color.White
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    Button(
                        onClick = {
                            incidentViewModel.selectVehicle(selectedVehicleId)
                            incidentViewModel.updateContext(
                                description      = description,
                                incidentDate     = LocalDate.now().format(dateFormatter),
                                incidentTime     = LocalTime.now().format(timeFormatter),
                                weather          = selectedWeather,
                                road             = selectedRoadState,
                                locationAddress  = locationAddress,
                                latitude         = latitude,
                                longitude        = longitude
                            )
                            onNext()
                        },
                        enabled = (vehicles.isEmpty() || selectedVehicleId.isNotBlank()) && description.length >= 10,
                        modifier = Modifier.fillMaxWidth().height(56.dp).shadow(8.dp, RoundedCornerShape(8.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Siguiente", style = MaterialTheme.typography.labelLarge)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            Column {
                Text("Ubicación y Contexto", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary, fontSize = 28.sp)
                Text("Confirma dónde y cómo ocurrió el incidente.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }

            if (vehicles.isNotEmpty()) {
                VehicleSelectorCard(
                    vehicles   = vehicles,
                    selectedId = selectedVehicleId,
                    onSelect   = { selectedVehicleId = it }
                )
            }

            // Tarjeta de ubicación GPS
            Card(
                modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
                shape    = RoundedCornerShape(16.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                        AsyncImage(
                            model              = "https://lh3.googleusercontent.com/aida-public/AB6AXuCc_qToMZu2Aur1b2w-unW_cHQJSUDLgI-Nz5YATww7Sf022JQKRU9lXpM5F3Fl-AQ3Uz3xC7c6C2YH8au1oygCt5vJ-LOrL5pFZ04phRkloVO_9jZQx3RJ7oCITG8PIBhekplwlgPDQDk2SBS8AEqQzPyPDMZ60D_hBtw7sF9w3w7H6x3I9PK2VnD6NrLHhbg6tYtoAN0c6Norbm-5-cfkFLVRRbK2iaRTirAIZYerWUhZtU4YretL1KC2N_2rzfcaVxIfk3JrrN0",
                            contentDescription = "Mapa",
                            modifier           = Modifier.fillMaxSize(),
                            contentScale       = ContentScale.Crop
                        )
                        Box(modifier = Modifier.align(Alignment.Center).size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.size(10.dp).background(Color.White, CircleShape))
                        }
                        // Overlay de carga
                        if (locationLoading) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(
                            if (locationLoading) Icons.Default.LocationSearching else Icons.Default.LocationOn,
                            null,
                            tint = if (locationLoading) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Ubicación GPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(
                                text  = if (locationLoading) "Buscando señal GPS..." else locationAddress,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            if (!locationLoading && latitude != null) {
                                Text(
                                    "%.5f, %.5f".format(latitude, longitude),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ContextInfoCard(Modifier.weight(1f), "Fecha", LocalDate.now().format(displayDateFormatter), Icons.Default.CalendarToday)
                ContextInfoCard(Modifier.weight(1f), "Hora",  LocalTime.now().format(displayTimeFormatter),  Icons.Default.Schedule)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Clima predominante", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContextChip("Soleado",  Icons.Default.WbSunny,   selectedWeather == WeatherCondition.SOLEADO)  { selectedWeather = WeatherCondition.SOLEADO }
                    ContextChip("Lluvioso", Icons.Default.WaterDrop,  selectedWeather == WeatherCondition.LLUVIOSO) { selectedWeather = WeatherCondition.LLUVIOSO }
                    ContextChip("Nublado",  Icons.Default.Cloud,       selectedWeather == WeatherCondition.NUBLADO)  { selectedWeather = WeatherCondition.NUBLADO }
                    ContextChip("Noche",    Icons.Default.NightsStay,  selectedWeather == WeatherCondition.NOCHE)    { selectedWeather = WeatherCondition.NOCHE }
                }

                Text("Estado de la vía", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContextChip("Buen estado", isSelected = selectedRoadState == RoadCondition.BUEN_ESTADO) { selectedRoadState = RoadCondition.BUEN_ESTADO }
                    ContextChip("Húmedo",      isSelected = selectedRoadState == RoadCondition.HUMEDO)      { selectedRoadState = RoadCondition.HUMEDO }
                    ContextChip("Huecos",      isSelected = selectedRoadState == RoadCondition.HUECOS)      { selectedRoadState = RoadCondition.HUECOS }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("¿Qué pasó?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${description.length}/500", style = MaterialTheme.typography.labelSmall, color = if (description.length < 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedTextField(
                    value         = description,
                    onValueChange = { if (it.length <= 500) description = it },
                    placeholder   = { Text("Describe brevemente el incidente... (mínimo 10 caracteres)") },
                    modifier      = Modifier.fillMaxWidth().height(120.dp),
                    shape         = RoundedCornerShape(12.dp),
                    isError       = description.isNotBlank() && description.length < 10,
                    trailingIcon  = { IconButton(onClick = { }) { Icon(Icons.Default.Mic, "Dictar", tint = MaterialTheme.colorScheme.primary) } },
                    colors        = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant)
                )
                if (description.isNotBlank() && description.length < 10) {
                    Text("Mínimo 10 caracteres.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(100.dp))
        }
    }
}

@Composable
private fun VehicleSelectorCard(
    vehicles: List<Vehicle>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Vehículo involucrado", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        vehicles.forEach { vehicle ->
            val isSelected = vehicle.id == selectedId
            Surface(
                onClick  = { onSelect(vehicle.id) },
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                color    = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.White,
                border   = androidx.compose.foundation.BorderStroke(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.DirectionsCar, null, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${vehicle.brand} ${vehicle.model}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(vehicle.plate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isSelected) Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ContextInfoCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Card(
        modifier = modifier.shadow(8.dp, RoundedCornerShape(12.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
        colors   = CardDefaults.cardColors(containerColor = Color.White),
        shape    = RoundedCornerShape(12.dp),
        border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Box {
            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(MaterialTheme.colorScheme.primary).align(Alignment.CenterStart))
            Column(modifier = Modifier.padding(16.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ContextChip(text: String, icon: ImageVector? = null, isSelected: Boolean, onClick: () -> Unit) {
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.White
    val contentColor   = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val borderColor    = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Surface(
        onClick  = onClick,
        modifier = Modifier.height(44.dp),
        shape    = RoundedCornerShape(10.dp),
        color    = containerColor,
        border   = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (icon != null) Icon(icon, null, tint = contentColor, modifier = Modifier.size(16.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, color = contentColor, fontSize = 13.sp)
        }
    }
}
