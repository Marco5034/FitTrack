package com.example.fittrack.presentation.common.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.EstadoDescanso

@Composable
fun RestTimerCard(
    tiempoRestanteSegundos: Int,
    duracionTotalSegundos: Int,
    estadoDescanso: EstadoDescanso,
    onStartTimer: (Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddSeconds: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Temporizador de descanso",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Descanso Inter-Serie",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                val minutos = tiempoRestanteSegundos / 60
                val segundos = tiempoRestanteSegundos % 60
                val tiempoFormateado = String.format("%02d:%02d", minutos, segundos)

                Text(
                    text = tiempoFormateado,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (tiempoRestanteSegundos <= 10 && estadoDescanso == EstadoDescanso.CORRIENDO) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val progreso = if (duracionTotalSegundos > 0) {
                tiempoRestanteSegundos.toFloat() / duracionTotalSegundos.toFloat()
            } else 0f

            LinearProgressIndicator(
                progress = { progreso.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                when (estadoDescanso) {
                    EstadoDescanso.CORRIENDO -> {
                        IconButton(onClick = onPauseTimer) {
                            Icon(Icons.Default.Pause, contentDescription = "Pausar")
                        }
                    }
                    EstadoDescanso.PAUSADO -> {
                        IconButton(onClick = onResumeTimer) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Reanudar")
                        }
                    }
                    else -> {
                        OutlinedButton(onClick = { onStartTimer(90) }) {
                            Text("Iniciar (1:30)")
                        }
                    }
                }

                if (estadoDescanso == EstadoDescanso.CORRIENDO || estadoDescanso == EstadoDescanso.PAUSADO) {
                    IconButton(onClick = { onAddSeconds(30) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = "+30s")
                            Text("+30s", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    IconButton(onClick = onResetTimer) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reiniciar")
                    }
                }
            }
        }
    }
}
