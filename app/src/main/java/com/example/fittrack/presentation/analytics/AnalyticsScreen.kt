package com.example.fittrack.presentation.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    state: AnalyticsUiState,
    onAbrirCoachIA: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard y Estadísticas") },
                actions = {
                    TextButton(onClick = onAbrirCoachIA) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Entrenador IA",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Coach IA")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Resumen de tu rendimiento físico y evolución corporal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Tarjeta de Ejercicio Favorito (Más frecuente)
            item {
                val favText = state.ejercicioFavoritoNombre?.let { "$it (${state.ejercicioFavoritoVeces} series)" } ?: "Aún sin datos"
                MetricCard(
                    title = "Ejercicio Favorito (Más Frecuente)",
                    value = favText,
                    subtitle = "Basado en la frecuencia de series realizadas",
                    icon = Icons.Default.Favorite
                )
            }

            // Tarjeta de Entrenamientos Totales
            item {
                MetricCard(
                    title = "Entrenamientos Completados",
                    value = "${state.totalEntrenamientos} sesiones",
                    subtitle = "Historial total registrado",
                    icon = Icons.Default.FitnessCenter
                )
            }

            // Tarjeta de Tonelaje Semanal
            item {
                MetricCard(
                    title = "Volumen (Tonelaje) Semanal",
                    value = "${String.format("%.1f", state.tonelajeSemanalLbs)} lbs",
                    subtitle = "Peso total movido en los últimos 7 días",
                    icon = Icons.Default.BarChart
                )
            }

            // Tarjeta de Tonelaje Histórico
            item {
                MetricCard(
                    title = "Tonelaje Histórico Acumulado",
                    value = "${String.format("%.1f", state.tonelajeTotalHistoricoLbs)} lbs",
                    subtitle = "Suma de todas las cargas levantadas",
                    icon = Icons.Default.Timeline
                )
            }

            // Tarjeta de Peso Corporal Actual
            item {
                MetricCard(
                    title = "Peso Corporal Actual",
                    value = state.pesoActualLbs?.let { "$it lbs" } ?: "Sin registro",
                    subtitle = "Última medición registrada",
                    icon = Icons.Default.MonitorWeight
                )
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
