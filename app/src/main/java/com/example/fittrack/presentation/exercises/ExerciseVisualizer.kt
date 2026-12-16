package com.example.fittrack.presentation.exercises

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
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.GrupoMuscular

@Composable
fun ExerciseVisualizer(
    equipamiento: Equipamiento,
    grupoMuscular: GrupoMuscular,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "exerciseAnimation")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2

            when (equipamiento) {
                Equipamiento.BARRA -> {
                    // Animación de barra con discos subiendo y bajando
                    val barY = centerY + offsetY
                    drawRect(
                        color = Color.LightGray,
                        topLeft = Offset(centerX - 90f, barY - 5f),
                        size = Size(180f, 10f)
                    )
                    // Discos de peso izquierdo y derecho
                    drawRect(
                        color = Color.DarkGray,
                        topLeft = Offset(centerX - 110f, barY - 20f),
                        size = Size(20f, 40f)
                    )
                    drawRect(
                        color = Color.DarkGray,
                        topLeft = Offset(centerX + 90f, barY - 20f),
                        size = Size(20f, 40f)
                    )
                    // Manos guía simuladas
                    drawCircle(color = Color.Cyan, radius = 8f, center = Offset(centerX - 40f, barY))
                    drawCircle(color = Color.Cyan, radius = 8f, center = Offset(centerX + 40f, barY))
                }
                Equipamiento.MANCUERNA -> {
                    // Animación de mancuernas subiendo y bajando
                    val dumbY = centerY + (offsetY * 0.8f)
                    drawCircle(color = Color.Gray, radius = 18f, center = Offset(centerX - 45f, dumbY))
                    drawCircle(color = Color.Gray, radius = 18f, center = Offset(centerX + 45f, dumbY))
                    drawRect(
                        color = Color.LightGray,
                        topLeft = Offset(centerX - 35f, dumbY - 4f),
                        size = Size(70f, 8f)
                    )
                }
                Equipamiento.POLEA -> {
                    // Animación de polea con cable y agarre
                    val cableY = centerY - 30f
                    val handleY = centerY + offsetY
                    drawLine(
                        color = Color.Gray,
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, handleY),
                        strokeWidth = 4f
                    )
                    drawRect(
                        color = Color.Cyan,
                        topLeft = Offset(centerX - 25f, handleY),
                        size = Size(50f, 12f)
                    )
                }
                else -> {
                    // Onda pulsante para peso corporal / máquina
                    val radius = 35f + (offsetY * 0.5f)
                    drawCircle(color = Color.Cyan.copy(alpha = 0.4f), radius = radius, center = Offset(centerX, centerY))
                    drawCircle(color = Color.Cyan, radius = 18f, center = Offset(centerX, centerY))
                }
            }
        }

        Text(
            text = "🎬 Animación Dinámica",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )
    }
}
