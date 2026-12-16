package com.example.fittrack.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.SesionEntrenamiento
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: HistoryUiState
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Historial de Entrenamientos") })
        }
    ) { innerPadding ->
        if (state.sesionesFinalizadas.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Aún no has completado ninguna sesión de entrenamiento.",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Al finalizar tu primer entrenamiento, verás la fecha, el volumen total movido y el desglose de todas tus series.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(state.sesionesFinalizadas, key = { it.id }) { sesion ->
                    val tonelaje = state.toneladasPorSesionMap[sesion.id] ?: 0.0
                    HistorialSesionCard(
                        sesion = sesion,
                        tonelajeLbs = tonelaje,
                        ejerciciosMap = state.ejerciciosMap
                    )
                }
            }
        }
    }
}

@Composable
fun HistorialSesionCard(
    sesion: SesionEntrenamiento,
    tonelajeLbs: Double,
    ejerciciosMap: Map<String, Ejercicio>
) {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val fechaTexto = formatter.format(Date(sesion.fechaInicioEpochMs))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sesion.nombre,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = fechaTexto,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tonelaje Total: ${String.format("%.1f", tonelajeLbs)} lbs",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            val seriesPorEjercicio = sesion.series.groupBy { it.ejercicioId }

            seriesPorEjercicio.forEach { (ejercicioId, seriesList) ->
                val ejNombre = ejerciciosMap[ejercicioId]?.nombre ?: "Ejercicio"
                Text(
                    text = "• $ejNombre (${seriesList.size} series)",
                    style = MaterialTheme.typography.bodyMedium
                )
                val resumenSeries = seriesList.joinToString(", ") { s ->
                    "${s.pesoUtilizadoLbs}lbs x ${s.repeticionesRealizadas}"
                }
                Text(
                    text = "   $resumenSeries",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
