package com.unab.chocapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unab.chocapp.di.AppModule
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashRed = Color(0xFFE8302A)
private val SplashNavy = Color(0xFF1A1A2E)
private val SplashRedMid = Color(0xFFBB020F)

/** Splash screen con gradiente rojo→azul marino, icono escudo+auto, anillo giratorio y barra de carga. */
@Composable
fun SplashScreen(onTimeout: (isLoggedIn: Boolean) -> Unit) {
    // Animación principal de entrada (escala + fade)
    val contentScale = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    var loadingProgress by remember { mutableStateOf(0f) }

    // Anillo giratorio decorativo
    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "ring_rotation"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LaunchedEffect(Unit) {
        // Verificar sesión activa en paralelo con la animación
        var isLoggedIn = false
        val sessionJob = launch {
            isLoggedIn = AppModule.instance.tokenStore.getToken() != null
        }

        // Entrada del contenido
        contentScale.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        contentAlpha.animateTo(1f, tween(500))

        // Simula carga progresiva
        repeat(20) {
            delay(60)
            loadingProgress += 0.05f
        }
        delay(300)
        sessionJob.join()
        onTimeout(isLoggedIn)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashRed, SplashRedMid, SplashNavy),
                    startY = 0f,
                    endY = Float.POSITIVE_INFINITY
                )
            )
    ) {
        // Círculos atmosféricos decorativos (blur)
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = 180.dp, y = (-60).dp)
                .blur(60.dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(250.dp)
                .offset(x = (-80).dp, y = 560.dp)
                .blur(50.dp)
                .background(SplashNavy.copy(alpha = 0.5f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .scale(contentScale.value)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Anillo giratorio + icono central
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                // Anillo externo giratorio
                Box(
                    modifier = Modifier
                        .size(155.dp)
                        .rotate(ringRotation)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                        .clip(
                            RoundedCornerShape(
                                topStart = 80.dp, topEnd = 80.dp,
                                bottomStart = 80.dp, bottomEnd = 80.dp
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.sweepGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.0f),
                                        Color.White.copy(alpha = 0.4f),
                                        Color.White.copy(alpha = 0.0f)
                                    )
                                )
                            )
                    )
                }

                // Círculo base del icono
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Icono escudo
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                    // Icono auto superpuesto (más pequeño)
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = SplashRed.copy(alpha = 0.9f),
                        modifier = Modifier
                            .size(30.dp)
                            .offset(y = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Nombre de la app
            Text(
                text = "ChocApp",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tu aliado en el camino",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Barra de carga
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 60.dp)
            ) {
                LinearProgressIndicator(
                    progress = { loadingProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Cargando Seguridad...",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
