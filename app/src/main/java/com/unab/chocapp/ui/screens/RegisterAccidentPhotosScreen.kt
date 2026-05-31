package com.unab.chocapp.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Canvas
import androidx.compose.foundation.Canvas
import coil.compose.AsyncImage
import com.unab.chocapp.domain.model.PHOTO_HOTSPOTS
import com.unab.chocapp.domain.model.PhotoAngle
import com.unab.chocapp.domain.model.PhotoHotspot
import com.unab.chocapp.ui.viewmodel.IncidentViewModel
import com.unab.chocapp.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterAccidentPhotosScreen(
    incidentViewModel: IncidentViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val uiState by incidentViewModel.uiState.collectAsState()
    val draft = uiState.draft
    val context = LocalContext.current

    var pendingAngle by remember { mutableStateOf<PhotoAngle?>(null) }
    var cameraUri    by remember { mutableStateOf<Uri?>(null) }

    val capturedPhotos = draft.photoSelections
    val capturedAngles = capturedPhotos.map { it.angle }.toSet()
    val capturedUris   = capturedPhotos.associate { it.angle to it.uri }
    val progress       = capturedPhotos.size.toFloat() / PHOTO_HOTSPOTS.size

    // ─── Launchers ───────────────────────────────────────────
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && cameraUri != null && pendingAngle != null) {
            incidentViewModel.addPhoto(cameraUri!!, pendingAngle!!)
        }
        pendingAngle = null; cameraUri = null
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && pendingAngle != null) incidentViewModel.addPhoto(uri, pendingAngle!!)
        pendingAngle = null
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val angle = pendingAngle ?: return@rememberLauncherForActivityResult
            val uri   = incidentViewModel.createCameraImageUri()
            cameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    // ─── Diálogo de opciones ─────────────────────────────────
    var showOptions by remember { mutableStateOf(false) }
    var dialogAngle by remember { mutableStateOf<PhotoAngle?>(null) }

    if (showOptions && dialogAngle != null) {
        PhotoSourceDialog(
            angle     = dialogAngle!!,
            hasPhoto  = capturedAngles.contains(dialogAngle),
            onCamera  = {
                showOptions  = false
                pendingAngle = dialogAngle
                val uri = incidentViewModel.createCameraImageUri()
                cameraUri = uri
                permissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onGallery = {
                showOptions  = false
                pendingAngle = dialogAngle
                galleryLauncher.launch("image/*")
            },
            onRemove  = { showOptions = false; dialogAngle?.let { incidentViewModel.removePhoto(it) } },
            onDismiss = { showOptions = false; dialogAngle = null }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Registro de Choque", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Help, "Ayuda", tint = MaterialTheme.colorScheme.primary) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().shadow(20.dp, spotColor = Color.Black.copy(alpha = 0.05f)),
                color = Color.White
            ) {
                Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape    = RoundedCornerShape(8.dp)
                    ) { Text("Borrador", color = MaterialTheme.colorScheme.secondary) }

                    Button(
                        onClick  = onNext,
                        enabled  = capturedPhotos.size >= 4,
                        modifier = Modifier.weight(2f).height(56.dp)
                            .shadow(8.dp, RoundedCornerShape(8.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        shape  = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Siguiente Paso", style = MaterialTheme.typography.labelLarge)
                                Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(20.dp))
                            }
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Fotografía tu vehículo", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f), fontSize = 24.sp)
                Text("Paso 2 de 4", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            }
            Text("Toca cada posición en el diagrama para añadir la foto.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // ─── Tarjeta de progreso ──────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(16.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White),
                border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${capturedPhotos.size} de ${PHOTO_HOTSPOTS.size} ángulos fotografiados", style = MaterialTheme.typography.labelLarge)
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress     = { progress },
                        modifier     = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color        = MaterialTheme.colorScheme.primary,
                        trackColor   = MaterialTheme.colorScheme.surfaceVariant
                    )
                    if (capturedPhotos.size < 4) {
                        Text(
                            "Se necesitan al menos ${4 - capturedPhotos.size} fotos más para continuar.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // ─── Diagrama del auto ────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(16.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White),
                border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier            = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Vista superior — toca cada posición", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, letterSpacing = 0.5.sp)

                    CarDiagramWithHotspots(
                        capturedAngles = capturedAngles,
                        capturedUris   = capturedUris,
                        onTap          = { angle ->
                            dialogAngle = angle
                            showOptions = true
                        }
                    )
                }
            }

            // ─── Ángulos extra (interior, odómetro, extra) ────
            val extraHotspots = PHOTO_HOTSPOTS.filter {
                it.angle in listOf(PhotoAngle.INTERIOR, PhotoAngle.ODOMETER, PhotoAngle.EXTRA)
            }
            if (extraHotspots.isNotEmpty()) {
                Text("Fotos adicionales", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    extraHotspots.forEach { hotspot ->
                        ExtraAngleTile(
                            modifier     = Modifier.weight(1f),
                            hotspot      = hotspot,
                            isCompleted  = hotspot.angle in capturedAngles,
                            photoUri     = capturedUris[hotspot.angle],
                            onTap        = { dialogAngle = hotspot.angle; showOptions = true }
                        )
                    }
                    // Relleno si no hay 3
                    repeat(3 - extraHotspots.size) { Spacer(Modifier.weight(1f)) }
                }
            }

            InstructionCard(Icons.Default.Lightbulb,        "Iluminación adecuada",   "Asegúrate de que la placa sea visible y no haya sombras fuertes.")
            InstructionCard(Icons.Default.SettingsEthernet, "Distancia recomendada",  "Mantente a 2-3 metros del vehículo para capturar el contexto.")
            Spacer(Modifier.height(100.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Diagrama de auto top-down con hotspots
// ─────────────────────────────────────────────────────────────────────────────

private data class HotspotSpec(
    val angle: PhotoAngle,
    val label: String,
    val xFrac: Float,   // 0..1 relativo al Box
    val yFrac: Float,
    val isRequired: Boolean
)

private val CAR_HOTSPOTS = listOf(
    HotspotSpec(PhotoAngle.FRONT,       "Frente",      0.50f, 0.03f, true),
    HotspotSpec(PhotoAngle.FRONT_LEFT,  "Frontal Izq", 0.10f, 0.16f, true),
    HotspotSpec(PhotoAngle.FRONT_RIGHT, "Frontal Der", 0.90f, 0.16f, true),
    HotspotSpec(PhotoAngle.LEFT,        "Lateral Izq", 0.04f, 0.50f, false),
    HotspotSpec(PhotoAngle.RIGHT,       "Lateral Der", 0.96f, 0.50f, false),
    HotspotSpec(PhotoAngle.REAR_LEFT,   "Trasero Izq", 0.10f, 0.84f, false),
    HotspotSpec(PhotoAngle.REAR_RIGHT,  "Trasero Der", 0.90f, 0.84f, false),
    HotspotSpec(PhotoAngle.REAR,        "Trasero",     0.50f, 0.97f, true),
)

@Composable
private fun CarDiagramWithHotspots(
    capturedAngles: Set<PhotoAngle>,
    capturedUris: Map<PhotoAngle, Uri>,
    onTap: (PhotoAngle) -> Unit
) {
    val carBodyColor   = Color(0xFFCFD8DC)
    val carDetailColor = Color(0xFF90A4AE)
    val wheelColor     = Color(0xFF37474F)
    val glassColor     = Color(0xFFB3D9F0).copy(alpha = 0.85f)
    val lineColor      = Color(0xFF607D8B)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .aspectRatio(0.52f)           // alto ≈ 1.9x ancho — vista superior del auto
    ) {
        val w = maxWidth
        val h = maxHeight
        val dotSize = 34.dp

        // ── Dibujo del auto ──────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sw = size.width
            val sh = size.height

            // Dimensiones del cuerpo del auto (centrado, ocupa ~54% del ancho, ~82% del alto)
            val cx = sw * 0.50f
            val bodyL = sw * 0.23f; val bodyR = sw * 0.77f
            val bodyT = sh * 0.09f; val bodyB = sh * 0.91f
            val bodyW = bodyR - bodyL; val bodyH = bodyB - bodyT
            val radius = bodyW * 0.22f

            // Sombra suave del cuerpo
            drawRoundRect(
                color        = Color(0x30000000),
                topLeft      = Offset(bodyL + 4f, bodyT + 6f),
                size         = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(radius)
            )
            // Cuerpo principal
            drawRoundRect(
                color        = carBodyColor,
                topLeft      = Offset(bodyL, bodyT),
                size         = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(radius)
            )
            // Borde del cuerpo
            drawRoundRect(
                color        = carDetailColor,
                topLeft      = Offset(bodyL, bodyT),
                size         = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(radius),
                style        = Stroke(width = 2.5f)
            )

            // ── Ruedas ──────────────────────────────────────
            val wW = bodyW * 0.20f; val wH = bodyH * 0.14f
            val wRadius = 6f
            val wXL = bodyL - wW * 0.42f; val wXR = bodyR - wW * 0.58f
            val wYF = bodyT + bodyH * 0.13f
            val wYR = bodyB - bodyH * 0.13f - wH

            listOf(wXL to wYF, wXR to wYF, wXL to wYR, wXR to wYR).forEach { (x, y) ->
                drawRoundRect(wheelColor, Offset(x, y), Size(wW, wH), CornerRadius(wRadius))
                // Aro de la llanta
                drawRoundRect(
                    color        = Color(0xFF78909C),
                    topLeft      = Offset(x + wW * 0.15f, y + wH * 0.2f),
                    size         = Size(wW * 0.7f, wH * 0.6f),
                    cornerRadius = CornerRadius(3f),
                    style        = Stroke(width = 1.5f)
                )
            }

            // ── Parabrisas delantero ─────────────────────────
            val wsInset = bodyW * 0.14f
            val wsT = bodyT + bodyH * 0.11f; val wsB = bodyT + bodyH * 0.29f
            drawRoundRect(
                color        = glassColor,
                topLeft      = Offset(bodyL + wsInset, wsT),
                size         = Size(bodyW - wsInset * 2, wsB - wsT),
                cornerRadius = CornerRadius(8f)
            )
            drawRoundRect(
                color        = Color(0xFF5BA4CC).copy(alpha = 0.5f),
                topLeft      = Offset(bodyL + wsInset, wsT),
                size         = Size(bodyW - wsInset * 2, wsB - wsT),
                cornerRadius = CornerRadius(8f),
                style        = Stroke(width = 1.5f)
            )

            // ── Parabrisas trasero ───────────────────────────
            val rwT = bodyT + bodyH * 0.71f; val rwB = bodyT + bodyH * 0.89f
            drawRoundRect(
                color        = glassColor,
                topLeft      = Offset(bodyL + wsInset, rwT),
                size         = Size(bodyW - wsInset * 2, rwB - rwT),
                cornerRadius = CornerRadius(8f)
            )
            drawRoundRect(
                color        = Color(0xFF5BA4CC).copy(alpha = 0.5f),
                topLeft      = Offset(bodyL + wsInset, rwT),
                size         = Size(bodyW - wsInset * 2, rwB - rwT),
                cornerRadius = CornerRadius(8f),
                style        = Stroke(width = 1.5f)
            )

            // ── Líneas de capó y maletero ────────────────────
            val hoodY = bodyT + bodyH * 0.305f
            drawLine(lineColor, Offset(bodyL + bodyW * 0.08f, hoodY), Offset(bodyR - bodyW * 0.08f, hoodY), 1.5f)
            val trunkY = bodyT + bodyH * 0.695f
            drawLine(lineColor, Offset(bodyL + bodyW * 0.08f, trunkY), Offset(bodyR - bodyW * 0.08f, trunkY), 1.5f)

            // ── Línea central del techo ──────────────────────
            val roofT = hoodY + 2f; val roofB = trunkY - 2f
            val roofInset = bodyW * 0.1f
            drawRoundRect(
                color        = carDetailColor.copy(alpha = 0.5f),
                topLeft      = Offset(bodyL + roofInset, roofT),
                size         = Size(bodyW - roofInset * 2, roofB - roofT),
                cornerRadius = CornerRadius(10f),
                style        = Stroke(width = 1f)
            )

            // ── Faros delanteros ─────────────────────────────
            val lightW = bodyW * 0.22f; val lightH = bodyH * 0.032f
            drawRoundRect(Color(0xFFFFF9C4), Offset(bodyL + bodyW * 0.08f, bodyT + bodyH * 0.065f), Size(lightW, lightH), CornerRadius(3f))
            drawRoundRect(Color(0xFFFFF9C4), Offset(bodyR - bodyW * 0.08f - lightW, bodyT + bodyH * 0.065f), Size(lightW, lightH), CornerRadius(3f))

            // ── Faros traseros ───────────────────────────────
            drawRoundRect(Color(0xFFFFCDD2), Offset(bodyL + bodyW * 0.08f, bodyB - bodyH * 0.095f), Size(lightW, lightH), CornerRadius(3f))
            drawRoundRect(Color(0xFFFFCDD2), Offset(bodyR - bodyW * 0.08f - lightW, bodyB - bodyH * 0.095f), Size(lightW, lightH), CornerRadius(3f))
        }

        // ── Hotspot circles superpuestos ─────────────────────
        CAR_HOTSPOTS.forEach { spec ->
            val isCompleted = spec.angle in capturedAngles
            val photoUri    = capturedUris[spec.angle]
            val offsetX     = w * spec.xFrac - dotSize / 2
            val offsetY     = h * spec.yFrac - dotSize / 2

            HotspotDot(
                modifier    = Modifier.offset(x = offsetX, y = offsetY).size(dotSize),
                label       = spec.label,
                isCompleted = isCompleted,
                isRequired  = spec.isRequired,
                photoUri    = photoUri,
                onClick     = { onTap(spec.angle) }
            )
        }
    }
}

@Composable
private fun HotspotDot(
    modifier: Modifier,
    label: String,
    isCompleted: Boolean,
    isRequired: Boolean,
    photoUri: Uri?,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    val bgColor by animateColorAsState(
        targetValue = when {
            isCompleted -> SuccessGreen
            isRequired  -> primary
            else        -> Color(0xFFB0BEC5)
        },
        animationSpec = tween(300), label = "bg"
    )

    val scale by animateFloatAsState(
        targetValue    = if (isCompleted) 1.15f else 1f,
        animationSpec  = tween(300),
        label          = "scale"
    )

    Column(
        modifier            = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(bgColor)
                .border(2.dp, Color.White, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                if (photoUri != null) {
                    AsyncImage(
                        model        = photoUri,
                        contentDescription = null,
                        modifier     = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    // Check overlay
                    Box(
                        modifier         = Modifier.fillMaxSize().background(SuccessGreen.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                } else {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            } else {
                Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tile para ángulos extra (interior, odómetro, extra)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ExtraAngleTile(
    modifier: Modifier,
    hotspot: PhotoHotspot,
    isCompleted: Boolean,
    photoUri: Uri?,
    onTap: () -> Unit
) {
    val borderColor = when {
        isCompleted -> SuccessGreen
        hotspot.isRequired -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bgColor = if (isCompleted) SuccessGreen.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(if (isCompleted) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        if (photoUri != null) {
            AsyncImage(
                model        = photoUri,
                contentDescription = hotspot.labelEs,
                modifier     = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier.fillMaxWidth().height(28.dp).align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.45f))
            )
            Text(hotspot.labelEs, style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))
            Box(
                modifier = Modifier.size(20.dp).align(Alignment.TopEnd).padding(3.dp).clip(CircleShape).background(SuccessGreen),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(12.dp)) }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    Icons.Default.AddAPhoto, null,
                    tint     = if (hotspot.isRequired) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
                )
                Text(hotspot.labelEs, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp,
                    color = if (hotspot.isRequired) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Diálogo fuente de foto
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PhotoSourceDialog(
    angle: PhotoAngle,
    hasPhoto: Boolean,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                PHOTO_HOTSPOTS.find { it.angle == angle }?.labelEs ?: angle.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PhotoOptionRow(Icons.Default.CameraAlt,    "Tomar foto con cámara",   onCamera)
                PhotoOptionRow(Icons.Default.PhotoLibrary, "Seleccionar de galería",  onGallery)
                if (hasPhoto) {
                    HorizontalDivider()
                    PhotoOptionRow(Icons.Default.Delete, "Eliminar foto", onRemove, isDestructive = true)
                }
            }
        },
        confirmButton  = {},
        dismissButton  = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun PhotoOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun InstructionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape    = RoundedCornerShape(12.dp),
        border   = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column {
                Text(title,       style = MaterialTheme.typography.labelLarge,  fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall,   color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
