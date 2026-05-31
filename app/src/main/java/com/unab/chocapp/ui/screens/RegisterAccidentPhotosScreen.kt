package com.unab.chocapp.ui.screens

import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
fun RegisterAccidentPhotosScreen(
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var progress by remember { mutableStateOf(0.375f) } // Simulated 3 of 8

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Registro de Choque", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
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
                Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = { },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar Borrador", color = MaterialTheme.colorScheme.secondary)
                    }
                    Button(
                        onClick = onNext,
                        modifier = Modifier.weight(2f).height(56.dp).shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = progress == 1f
                    ) {
                        Text("Siguiente Paso", style = MaterialTheme.typography.labelLarge)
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
                .verticalScroll(rememberScrollState())
        ) {
            // Title Section
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Fotografía tu vehículo",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Paso 2 de 4",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Text(
                text = "Captura los 8 ángulos obligatorios para el reporte oficial de la aseguradora.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Progress Overview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "${(progress * 8).toInt()} de 8 ángulos fotografiados", style = MaterialTheme.typography.labelLarge)
                        Text(text = "${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Car Illustration with Hotspots (Mocked visual)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .border(androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Background pattern (dots)
                // In Compose we could draw this but let's focus on the main content
                
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDztzaEScVAwdebL_rAXrt4-n_d305jmroRogzMMvvVXbcEkdz12EztdgiQzXwOBJc_7Lp495W6OOGQegl1Ist-l-S9-I-fvTnmylEm7VjSLz3rNUzucgEE-VHCsEEnx6THDdaq5hVbNwjgRvTrXi0CAXKcRFKGraQ_5wcaqMIRokAvnhlL9cuDjQB-9YaRG4l7_DrPkXHx_6hjcDK-vw0ar_VSIcHAJ5IqdXCB0lSKCqoTOJRCv_GiGWoxEpgkIDxCcNtpJcKRVHk",
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(0.6f).graphicsLayer(alpha = 0.4f),
                    contentScale = ContentScale.Fit
                )

                // Hotspots (Simplified implementation for a few points)
                Hotspot(Modifier.align(Alignment.TopCenter), "Frente", true)
                Hotspot(Modifier.align(Alignment.TopStart).padding(start = 40.dp, top = 60.dp), "Frontal Izq", false)
                Hotspot(Modifier.align(Alignment.TopEnd).padding(end = 40.dp, top = 60.dp), "Frontal Der", true)
                Hotspot(Modifier.align(Alignment.CenterStart).padding(start = 20.dp), "Lado Izq", false)
                Hotspot(Modifier.align(Alignment.CenterEnd).padding(end = 20.dp), "Lado Der", false)
                Hotspot(Modifier.align(Alignment.BottomStart).padding(start = 40.dp, bottom = 60.dp), "Trasero Izq", false)
                Hotspot(Modifier.align(Alignment.BottomEnd).padding(end = 40.dp, bottom = 60.dp), "Trasero Der", false)
                Hotspot(Modifier.align(Alignment.BottomCenter), "Trasero", true)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Instructions
            Text(text = "Instrucciones de cumplimiento", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            InstructionCard(Icons.Default.Lightbulb, "Iluminación Adecuada", "Asegúrate de que la placa sea visible y no haya sombras fuertes cubriendo el daño.")
            Spacer(modifier = Modifier.height(12.dp))
            InstructionCard(Icons.Default.SettingsEthernet, "Distancia Recomendada", "Mantente a 2-3 metros del vehículo para capturar el contexto del entorno.")
            
            Spacer(modifier = Modifier.height(120.dp))
        }
    }
}

@Composable
fun Hotspot(modifier: Modifier, label: String, isCompleted: Boolean) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, CircleShape)
                .background(Color.White, CircleShape)
                .border(2.dp, if (isCompleted) Color(0xFF27AE60) else MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF27AE60), modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(20.dp))
            }
        }
        Surface(
            color = Color.White.copy(alpha = 0.9f),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.padding(top = 4.dp).shadow(2.dp, RoundedCornerShape(4.dp))
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp)
        }
    }
}

@Composable
fun InstructionCard(icon: ImageVector, title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// Fixed graphicsLayer for older compose versions if needed, but 1.7+ has it
fun Modifier.graphicsLayer(alpha: Float): Modifier = this.then(Modifier.drawWithContent {
    drawContent()
})
