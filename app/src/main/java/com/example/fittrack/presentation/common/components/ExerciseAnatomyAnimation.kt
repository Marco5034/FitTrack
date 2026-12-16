package com.example.fittrack.presentation.common.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.Equipamiento

@Composable
fun ExerciseAnatomyAnimation(
    ejercicio: Ejercicio,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "anatomyAnim")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color(0xFF0A0A0A), shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2
            val cy = size.height / 2

            when (ejercicio.equipamiento) {
                Equipamiento.BARRA -> {
                    // Banco y Figura haciendo Press con Barra
                    drawRect(
                        color = Color.DarkGray,
                        topLeft = Offset(cx - 50f, cy + 30f),
                        size = Size(100f, 8f)
                    )
                    // Músculo enfocado con brillo azul pulsante
                    drawCircle(
                        color = Color(0xFF2196F3).copy(alpha = 0.5f + (animProgress * 0.5f)),
                        radius = 26f + (animProgress * 6f),
                        center = Offset(cx, cy + 5f)
                    )
                    // Barra moviéndose verticalmente
                    val barY = cy - 10f - (animProgress * 45f)
                    drawRect(
                        color = Color.LightGray,
                        topLeft = Offset(cx - 75f, barY - 4f),
                        size = Size(150f, 8f)
                    )
                    // Discos
                    drawRect(
                        color = Color.DarkGray,
                        topLeft = Offset(cx - 95f, barY - 18f),
                        size = Size(20f, 36f)
                    )
                    drawRect(
                        color = Color.DarkGray,
                        topLeft = Offset(cx + 75f, barY - 18f),
                        size = Size(20f, 36f)
                    )
                }
                Equipamiento.MANCUERNA -> {
                    // Mancuernas subiendo y bajando
                    drawCircle(
                        color = Color(0xFF2196F3).copy(alpha = 0.6f + (animProgress * 0.4f)),
                        radius = 22f,
                        center = Offset(cx, cy)
                    )
                    val dumbY = cy + 20f - (animProgress * 50f)
                    drawCircle(color = Color.Gray, radius = 16f, center = Offset(cx - 50f, dumbY))
                    drawCircle(color = Color.Gray, radius = 16f, center = Offset(cx + 50f, dumbY))
                    drawRect(
                        color = Color.LightGray,
                        topLeft = Offset(cx - 40f, dumbY - 4f),
                        size = Size(80f, 8f)
                    )
                }
                else -> {
                    // Animación genérica para poleas / peso corporal
                    val pulseRadius = 30f + (animProgress * 15f)
                    drawCircle(
                        color = Color(0xFF2196F3).copy(alpha = 0.4f),
                        radius = pulseRadius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFF2196F3),
                        radius = 20f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Text(
            text = "⚡ Animación Técnica 3D",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF2196F3),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )
    }
}
