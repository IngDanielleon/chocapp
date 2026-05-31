package com.unab.chocapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.unab.chocapp.ui.theme.SuccessGreen

private val IncidentSent = Color(0xFF27AE60)
private val IncidentSentBg = Color(0xFFEAF7EF)

/** Detalle completo de un incidente: badge estado, galería horizontal, timeline de progreso y acciones. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Accidente",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Badge de estado + encabezado de fecha/ubicación
                IncidentHeader()

                // Tarjeta del vehículo involucrado
                VehicleInfoCard()

                // Galería: Ángulos Generales
                PhotoGallerySection(
                    title = "Ángulos Generales",
                    photos = listOf(
                        "https://lh3.googleusercontent.com/aida-public/AB6AXuCIphR6Xz3_A0YdZaHYvVQM_AqFVkQPEOqWZ9fSK0_PbnNG58Ed0nRHMAweOlQjNxZodSk2xvk-S8xZd2q3aY_x8DwDMIXYe9oWMiOccGvL5qRDE0f1pQ0v7VnWG47EOS4jGzhaPl46nMLNpQxi15Xsf77OJ9gEGZUS7u_hPR_gD6uCjiZG_UPUUBz7Uk5pKvKpIMIMeZGMEV0yg0Qi71sGIV1LAf3rNfSlaquL2qHa277vRX3qA73ArA9OPcdw3e_kkQkEoolzRLU" to "Frente",
                        "https://lh3.googleusercontent.com/aida-public/AB6AXuB0YmA7yNEXgtvprlaIcC9SPXL2tcJJnL6lUOzZ8wmoWZcc4EIGvA320DsoonaHkWro92OAdR2Gy7-qF1smoaBoTSBDyYd2NzBSk1zUSCmnV5M8cD9PtkS-MPu0Aq7XbkzH8BeVXuFRrySIDKNLy7M4zJklAUCMRtgJA2DetbvEgQ9GGKd7GRNCgXb6zPKu1lorvs1zR6W0XbxIPaGUpWL6OL05u5Au00A9s3e8cAP4vPKB74oFsdUx5pE_4SvJ81Gasu0N7IOZdDs" to "Lateral Izq",
                        "https://lh3.googleusercontent.com/aida-public/AB6AXuCIphR6Xz3_A0YdZaHYvVQM_AqFVkQPEOqWZ9fSK0_PbnNG58Ed0nRHMAweOlQjNxZodSk2xvk-S8xZd2q3aY_x8DwDMIXYe9oWMiOccGvL5qRDE0f1pQ0v7VnWG47EOS4jGzhaPl46nMLNpQxi15Xsf77OJ9gEGZUS7u_hPR_gD6uCjiZG_UPUUBz7Uk5pKvKpIMIMeZGMEV0yg0Qi71sGIV1LAf3rNfSlaquL2qHa277vRX3qA73ArA9OPcdw3e_kkQkEoolzRLU" to "Trasero"
                    )
                )

                // Galería: Vehículos de Terceros
                PhotoGallerySection(
                    title = "Vehículos de Terceros",
                    photos = listOf(
                        "https://lh3.googleusercontent.com/aida-public/AB6AXuB0YmA7yNEXgtvprlaIcC9SPXL2tcJJnL6lUOzZ8wmoWZcc4EIGvA320DsoonaHkWro92OAdR2Gy7-qF1smoaBoTSBDyYd2NzBSk1zUSCmnV5M8cD9PtkS-MPu0Aq7XbkzH8BeVXuFRrySIDKNLy7M4zJklAUCMRtgJA2DetbvEgQ9GGKd7GRNCgXb6zPKu1lorvs1zR6W0XbxIPaGUpWL6OL05u5Au00A9s3e8cAP4vPKB74oFsdUx5pE_4SvJ81Gasu0N7IOZdDs" to "Vehículo 1",
                        "https://lh3.googleusercontent.com/aida-public/AB6AXuCIphR6Xz3_A0YdZaHYvVQM_AqFVkQPEOqWZ9fSK0_PbnNG58Ed0nRHMAweOlQjNxZodSk2xvk-S8xZd2q3aY_x8DwDMIXYe9oWMiOccGvL5qRDE0f1pQ0v7VnWG47EOS4jGzhaPl46nMLNpQxi15Xsf77OJ9gEGZUS7u_hPR_gD6uCjiZG_UPUUBz7Uk5pKvKpIMIMeZGMEV0yg0Qi71sGIV1LAf3rNfSlaquL2qHa277vRX3qA73ArA9OPcdw3e_kkQkEoolzRLU" to "Placa"
                    )
                )

                // Timeline de estado
                IncidentTimeline()
            }

            // Botones de acción fijos en la parte inferior
            IncidentActionButtons()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun IncidentHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Badge estado enviado
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(IncidentSentBg)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = IncidentSent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Enviado a Aseguradora",
                style = MaterialTheme.typography.labelMedium,
                color = IncidentSent,
                fontWeight = FontWeight.Bold
            )
        }

        // Fecha y título
        Text(
            text = "12 Oct 2023 – Calle 100, Bogotá",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Ubicación
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Calle 100 #15-30, Bogotá",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VehicleInfoCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = Color.Black.copy(alpha = 0.08f)
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Toyota Corolla",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Placa: XYZ-789",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Badges de color y modelo
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VehicleBadge("Blanco")
                    VehicleBadge("2021")
                }
            }
            // Icono del auto
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
private fun VehicleBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

/** Galería de fotos con scroll horizontal, cada imagen tiene una etiqueta inferior. */
@Composable
private fun PhotoGallerySection(title: String, photos: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            items(photos.size) { index ->
                val (url, label) = photos[index]
                PhotoCard(url = url, label = label)
            }
        }
    }
}

@Composable
private fun PhotoCard(url: String, label: String) {
    Box(
        modifier = Modifier
            .size(width = 160.dp, height = 120.dp)
            .clip(RoundedCornerShape(10.dp))
            .shadow(4.dp, RoundedCornerShape(10.dp))
    ) {
        AsyncImage(
            model = url,
            contentDescription = label,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Gradiente + etiqueta inferior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .align(Alignment.BottomCenter)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                    )
                )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            fontSize = 10.sp
        )
    }
}

/** Timeline vertical de seguimiento del incidente. */
@Composable
private fun IncidentTimeline() {
    val steps = listOf(
        Triple("Notificado", "Accidente registrado", true),
        Triple("Fotos cargadas", "8 ángulos completos", true),
        Triple("Reportado", "Enviado a SURA Seguros", true),
        Triple("En revisión", "Perito asignado", false)
    )

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(
            text = "Estado del proceso",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        steps.forEachIndexed { index, (title, subtitle, completed) ->
            TimelineStep(
                title = title,
                subtitle = subtitle,
                isCompleted = completed,
                isLast = index == steps.lastIndex
            )
        }
    }
}

@Composable
private fun TimelineStep(
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Indicador visual (línea + círculo)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) SuccessGreen else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(
                            if (isCompleted) SuccessGreen.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        // Texto del paso
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp, bottom = if (!isLast) 16.dp else 0.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Botones de acción: Generar reporte, Compartir y Contactar. */
@Composable
private fun IncidentActionButtons() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botón primario
        Button(
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(
                    8.dp,
                    RoundedCornerShape(8.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                ),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Article, contentDescription = null, modifier = Modifier.size(20.dp))
                Text("Generar reporte", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Botones secundarios
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "Compartir",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            OutlinedButton(
                onClick = { },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1565C0))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = null,
                        tint = Color(0xFF1565C0),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "Contactar",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF1565C0)
                    )
                }
            }
        }
    }
}
