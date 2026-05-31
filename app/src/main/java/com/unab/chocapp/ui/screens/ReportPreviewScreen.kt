package com.unab.chocapp.ui.screens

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.unab.chocapp.ui.viewmodel.IncidentEvent
import com.unab.chocapp.ui.viewmodel.IncidentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPreviewScreen(
    incidentViewModel: IncidentViewModel,
    onBack: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    val uiState        by incidentViewModel.uiState.collectAsState()
    val snackbarState  = remember { SnackbarHostState() }

    // Consumir eventos del ViewModel
    LaunchedEffect(Unit) {
        incidentViewModel.events.collect { event ->
            when (event) {
                is IncidentEvent.SubmitSuccess -> onSubmitSuccess()
                is IncidentEvent.ShowError     -> snackbarState.showSnackbar(
                    message     = event.message,
                    actionLabel = "OK",
                    duration    = SnackbarDuration.Long
                )
                is IncidentEvent.OpenPdf       -> Unit
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost   = { SnackbarHost(snackbarState) },
        topBar = {
            TopAppBar(
                title = { Text("Previsualización", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Print, contentDescription = "Imprimir")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // PDF Document Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(12.dp), spotColor = Color.Black.copy(alpha = 0.1f)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape  = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column {
                    // PDF Header
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text(text = "ChocApp", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(text = "Sistema Inteligente de Reportes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "PDF OFICIAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Expedido: 24/10/2023", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(text = "Reporte de Incidente #ACC-9041", style = MaterialTheme.typography.headlineMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 8.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text  = uiState.draft.locationAddress.ifBlank { "Bogotá, Colombia" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // PDF Body
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(32.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader("Ubicación Precisa")
                                Box(modifier = Modifier.aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp)).border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))) {
                                    AsyncImage(
                                        model              = "https://lh3.googleusercontent.com/aida-public/AB6AXuDSHXh5iRrRfHIqMVMXdt4cMQtITrvwFBn1W8qtO3loxt_yYXPte4jYTqo2Q7I3EUcnP4sI9IDONBwR5WtW0ebFiZ6dU_8bl9jw-uSIF2ShPR-fbl75-f3xrXLJtShmzx5ttHkUp2KyotO5VHpUxprULQ9A-cMa1AfnUlYBBTLO95D_Vg0dnnfQyqyqcEUeZ0eHKEoyjqZGIzv05oPyx7aWHgLbS1CMMLjDvKYfNrxY6EV1VlKSwGJzyLWB7k5a6sf-kIkPSOO1C2c",
                                        contentDescription = null,
                                        modifier           = Modifier.fillMaxSize(),
                                        contentScale       = ContentScale.Crop
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader("Datos del Vehículo")
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DataRow("Placa:", "KLT-592")
                                    DataRow("Marca:", "Mazda CX-5 (2022)")
                                    DataRow("Seguro:", "Sura #88219-A", true)
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader("Resumen de Evidencia")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                EvidenceThumbnail(Modifier.weight(1f), "https://lh3.googleusercontent.com/aida-public/AB6AXuCIphR6Xz3_A0YdZaHYvVQM_AqFVkQPEOqWZ9fSK0_PbnNG58Ed0nRHMAweOlQjNxZodSk2xvk-S8xZd2q3aY_x8DwDMIXYe9oWMiOccGvL5qRDE0f1pQ0v7VnWG47EOS4jGzhaPl46nMLNpQxi15Xsf77OJ9gEGZUS7u_hPR_gD6uCjiZG_UPUUBz7Uk5pKvKpIMIMeZGMEV0yg0Qi71sGIV1LAf3rNfSlaquL2qHa277vRX3qA73ArA9OPcdw3e_kkQkEoolzRLU")
                                EvidenceThumbnail(Modifier.weight(1f), "https://lh3.googleusercontent.com/aida-public/AB6AXuB0YmA7yNEXgtvprlaIcC9SPXL2tcJJnL6lUOzZ8wmoWZcc4EIGvA320DsoonaHkWro92OAdR2Gy7-qF1smoaBoTSBDyYd2NzBSk1zUSCmnV5M8cD9PtkS-MPu0Aq7XbkzH8BeVXuFRrySIDKNLy7M4zJklAUCMRtgJA2DetbvEgQ9GGKd7GRNCgXb6zPKu1lorvs1zR6W0XbxIPaGUpWL6OL05u5Au00A9s3e8cAP4vPKB74oFsdUx5pE_4SvJ81Gasu0N7IOZdDs")
                                Box(
                                    modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Text(text = "+4 fotos", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow).padding(16.dp)
                        ) {
                            Text(
                                text  = "Nota Legal: Este documento constituye una recopilación digital preliminar de los hechos ocurridos. La veracidad de la información está sujeta a la validación por parte de peritos autorizados.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // PDF Footer
                    Row(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHighest).padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Certificado por ChocApp Digital ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Página 1 de 1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
                    }
                }
            }

            // Botones de acción
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(bottom = 32.dp)) {
                // Botón principal: Enviar a la API
                Button(
                    onClick  = { incidentViewModel.submitIncident() },
                    enabled  = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    shape  = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (uiState.isSubmitting) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            Text("Enviando reporte...", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                            Text("Enviar a aseguradora", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionButton(Modifier.weight(1f), Icons.Default.Download, "Descargar")
                    ActionButton(Modifier.weight(1f), Icons.Default.Share, "WhatsApp", Color(0xFF25D366).copy(alpha = 0.1f), Color(0xFF075E54))
                    ActionButton(Modifier.weight(1f), Icons.Default.Edit, "Editar")
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Column {
        Text(text = title.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.surfaceVariant)
    }
}

@Composable
fun DataRow(label: String, value: String, isPrimary: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun EvidenceThumbnail(modifier: Modifier, url: String) {
    Box(modifier = modifier.aspectRatio(1f).clip(RoundedCornerShape(8.dp)).border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))) {
        AsyncImage(model = url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
fun ActionButton(modifier: Modifier, icon: ImageVector, label: String, bgColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest, contentColor: Color = MaterialTheme.colorScheme.onSurface) {
    Button(
        onClick = { },
        modifier = modifier.height(56.dp),
        shape    = RoundedCornerShape(12.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = contentColor)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
        }
    }
}
