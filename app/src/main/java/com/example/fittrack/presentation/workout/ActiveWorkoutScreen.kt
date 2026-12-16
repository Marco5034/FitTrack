package com.example.fittrack.presentation.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.TipoSerie
import com.example.fittrack.presentation.common.components.ExerciseExplanationDialog
import com.example.fittrack.presentation.common.components.ExercisePreviewCard
import com.example.fittrack.presentation.common.components.RestTimerCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    state: ActiveWorkoutUiState,
    onActualizarSerie: (String, Double, Int, Float?, Boolean, TipoSerie) -> Unit,
    onAgregarSerie: (String) -> Unit,
    onEliminarSerie: (String) -> Unit,
    onFinalizarEntrenamiento: (() -> Unit) -> Unit,
    onCancelarEntrenamiento: (() -> Unit) -> Unit,
    onMostrarExplicacion: (TipoSerie?) -> Unit,
    onStartTimer: (Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddSeconds: (Int) -> Unit,
    onRefrescar: () -> Unit,
    onCambiarIndex: (Int) -> Unit,
    onBloquearEjercicio: (String) -> Unit,
    onDesbloquearEjercicio: (String) -> Unit,
    onIrARutinas: () -> Unit,
    onNavegarAHistorial: () -> Unit
) {
    var showConfirmFinalizarDialog by remember { mutableStateOf(false) }
    var showConfirmCancelarDialog by remember { mutableStateOf(false) }
    var showIncompleteSetsDialog by remember { mutableStateOf(false) }
    var pendingNextIndex by remember { mutableStateOf<Int?>(null) }

    val sesion = state.sesionActiva

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = sesion?.nombre ?: "Sin entrenamiento activo",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (sesion != null) {
                            Text(
                                text = "Tonelaje acumulado: ${String.format("%.1f", state.tonelajeTotalLbs)} lbs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    if (sesion != null) {
                        IconButton(onClick = { showConfirmCancelarDialog = true }) {
                            Icon(Icons.Default.Close, contentDescription = "Cancelar", tint = MaterialTheme.colorScheme.error)
                        }
                        IconButton(
                            onClick = {
                                val todasSeriesSesionCompletadas = sesion.series.all { it.completada }
                                if (!todasSeriesSesionCompletadas) {
                                    showIncompleteSetsDialog = true
                                } else {
                                    showConfirmFinalizarDialog = true
                                }
                            }
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Finalizar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (sesion == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No tienes ningún entrenamiento en proceso.",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Dirígete a la pestaña 'Rutinas' para seleccionar un día de entrenamiento e iniciar tu sesión.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(0.85f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = onIrARutinas,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ir a Rutinas")
                    }

                    OutlinedButton(
                        onClick = onRefrescar,
                        enabled = !state.isRefreshing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Actualizando...")
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Actualizar Estado")
                        }
                    }
                }
            }
        } else {
            val seriesPorEjercicio = sesion.series.groupBy { it.ejercicioId }
            val ejerciciosIds = seriesPorEjercicio.keys.toList()

            if (ejerciciosIds.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Este entrenamiento no tiene ejercicios configurados.")
                }
            } else {
                val currentIndex = state.ejercicioActualIndex.coerceIn(0, ejerciciosIds.size - 1)
                val ejercicioIdActual = ejerciciosIds[currentIndex]
                val ejercicio = state.ejerciciosMap[ejercicioIdActual]
                val seriesList = seriesPorEjercicio[ejercicioIdActual] ?: emptyList()
                val isLocked = state.ejerciciosBloqueados.contains(ejercicioIdActual)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Card de Temporizador de Descanso
                    RestTimerCard(
                        tiempoRestanteSegundos = state.descanso.tiempoRestanteSegundos,
                        duracionTotalSegundos = state.descanso.duracionObjetivoSegundos,
                        estadoDescanso = state.descanso.estado,
                        onStartTimer = onStartTimer,
                        onPauseTimer = onPauseTimer,
                        onResumeTimer = onResumeTimer,
                        onResetTimer = onResetTimer,
                        onAddSeconds = onAddSeconds
                    )

                    // Tarjeta del Ejercicio Actual (Ocupa el centro)
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            EjercicioTablaCard(
                                ejercicio = ejercicio,
                                series = seriesList,
                                isLocked = isLocked,
                                onActualizarSerie = onActualizarSerie,
                                onAgregarSerie = { onAgregarSerie(ejercicioIdActual) },
                                onEliminarSerie = onEliminarSerie,
                                onExplicacionClicked = { tipo -> onMostrarExplicacion(tipo) },
                                onDesbloquearClick = { onDesbloquearEjercicio(ejercicioIdActual) }
                            )
                        }
                    }

                    // Botones de Navegación (Anterior / Siguiente) ubicados hasta ABAJO
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { if (currentIndex > 0) onCambiarIndex(currentIndex - 1) },
                                enabled = currentIndex > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Anterior")
                            }

                            Text(
                                text = "${currentIndex + 1} / ${ejerciciosIds.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Button(
                                onClick = {
                                    val todasCompletadas = seriesList.isNotEmpty() && seriesList.all { it.completada }
                                    if (!isLocked && !todasCompletadas) {
                                        pendingNextIndex = currentIndex + 1
                                        showIncompleteSetsDialog = true
                                    } else {
                                        if (!isLocked) onBloquearEjercicio(ejercicioIdActual)
                                        if (currentIndex < ejerciciosIds.size - 1) {
                                            onCambiarIndex(currentIndex + 1)
                                        } else {
                                            val todasSeriesSesionCompletadas = sesion.series.all { it.completada }
                                            if (!todasSeriesSesionCompletadas) {
                                                showIncompleteSetsDialog = true
                                            } else {
                                                showConfirmFinalizarDialog = true
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentIndex < ejerciciosIds.size - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(if (currentIndex < ejerciciosIds.size - 1) "Siguiente" else "Finalizar")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (currentIndex < ejerciciosIds.size - 1) Icons.Default.ChevronRight else Icons.Default.Check,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }
            }
        }

        // Diálogo de explicación de tipo de serie
        state.explicacionTipoSerie?.let { tipo ->
            ExerciseExplanationDialog(
                tipoSerie = tipo,
                onDismiss = { onMostrarExplicacion(null) }
            )
        }

        if (showIncompleteSetsDialog) {
            AlertDialog(
                onDismissRequest = { showIncompleteSetsDialog = false },
                title = { Text("Series Incompletas") },
                text = { Text("Hay series que no han sido marcadas como completadas (✓). ¿Estás seguro de continuar o finalizar el entrenamiento?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showIncompleteSetsDialog = false
                            val seriesPorEjercicio = sesion?.series?.groupBy { it.ejercicioId } ?: emptyMap()
                            val ejerciciosIds = seriesPorEjercicio.keys.toList()
                            val currentIndex = state.ejercicioActualIndex.coerceIn(0, ejerciciosIds.size - 1)
                            onBloquearEjercicio(ejerciciosIds[currentIndex])
                            pendingNextIndex?.let { nextIdx ->
                                if (nextIdx < ejerciciosIds.size) {
                                    onCambiarIndex(nextIdx)
                                } else {
                                    showConfirmFinalizarDialog = true
                                }
                            }
                            pendingNextIndex = null
                        }
                    ) {
                        Text("Sí, Continuar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showIncompleteSetsDialog = false }) {
                        Text("Revisar Series")
                    }
                }
            )
        }

        if (showConfirmFinalizarDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmFinalizarDialog = false },
                title = { Text("¿Finalizar Entrenamiento?") },
                text = { Text("¡Excelente trabajo! Se guardarán todas las series registradas en tu historial.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmFinalizarDialog = false
                            onFinalizarEntrenamiento {
                                onNavegarAHistorial()
                            }
                        }
                    ) {
                        Text("Finalizar y Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmFinalizarDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (showConfirmCancelarDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmCancelarDialog = false },
                title = { Text("¿Cancelar Entrenamiento?") },
                text = { Text("Los datos registrados en este entrenamiento no se guardarán en tu historial.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConfirmCancelarDialog = false
                            onCancelarEntrenamiento {
                                onNavegarAHistorial()
                            }
                        }
                    ) {
                        Text("Sí, Cancelar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmCancelarDialog = false }) {
                        Text("Volver al Entrenamiento")
                    }
                }
            )
        }
    }
}

@Composable
fun EjercicioTablaCard(
    ejercicio: Ejercicio?,
    series: List<SerieRegistro>,
    isLocked: Boolean,
    onActualizarSerie: (String, Double, Int, Float?, Boolean, TipoSerie) -> Unit,
    onAgregarSerie: () -> Unit,
    onEliminarSerie: (String) -> Unit,
    onExplicacionClicked: (TipoSerie) -> Unit,
    onDesbloquearClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (ejercicio != null) {
            ExercisePreviewCard(ejercicio = ejercicio)
        }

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
                    if (isLocked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = "Bloqueado", tint = MaterialTheme.colorScheme.secondary)
                            TextButton(onClick = onDesbloquearClick) {
                                Text("Desbloquear")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cabecera de la tabla con espacio holgado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", modifier = Modifier.weight(0.4f), style = MaterialTheme.typography.labelMedium)
                    Text("Tipo", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.labelMedium)
                    Text("Lbs", modifier = Modifier.weight(1.6f), style = MaterialTheme.typography.labelMedium)
                    Text("Reps", modifier = Modifier.weight(1.3f), style = MaterialTheme.typography.labelMedium)
                    Text("RPE", modifier = Modifier.weight(1.1f), style = MaterialTheme.typography.labelMedium)
                    Text("✓", modifier = Modifier.weight(0.8f), style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(28.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                series.forEach { serie ->
                    SerieFilaItem(
                        serie = serie,
                        isLocked = isLocked,
                        onActualizar = { peso, reps, rpe, completada, tipo ->
                            onActualizarSerie(serie.id, peso, reps, rpe, completada, tipo)
                        },
                        onEliminar = { onEliminarSerie(serie.id) },
                        onExplicacionClicked = onExplicacionClicked
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!isLocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAgregarSerie,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar Serie")
                        }
                    }
                } else {
                    Text(
                        text = "🔒 Ejercicio completado y bloqueado. Toca 'Desbloquear' si necesitas corregir algo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun SerieFilaItem(
    serie: SerieRegistro,
    isLocked: Boolean,
    onActualizar: (Double, Int, Float?, Boolean, TipoSerie) -> Unit,
    onEliminar: () -> Unit,
    onExplicacionClicked: (TipoSerie) -> Unit
) {
    var pesoInput by remember(serie.pesoUtilizadoLbs) { mutableStateOf(serie.pesoUtilizadoLbs.toString()) }
    var repsInput by remember(serie.repeticionesRealizadas) { mutableStateOf(serie.repeticionesRealizadas.toString()) }
    var rpeInput by remember(serie.rpe) { mutableStateOf(serie.rpe?.toString() ?: "") }
    var expandedTipoMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Número de Serie
        Text(
            text = "${serie.numeroSerie}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(0.4f)
        )

        // Selector de Tipo de Serie
        Box(modifier = Modifier.weight(1.5f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(enabled = !isLocked) { expandedTipoMenu = true }
                    .padding(2.dp)
            ) {
                Text(
                    text = when (serie.tipoSerie) {
                        TipoSerie.EFECTIVA -> "Efect"
                        TipoSerie.CALENTAMIENTO -> "Calen"
                        TipoSerie.DROP_SET -> "Drop"
                        TipoSerie.FALLO -> "Fallo"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(2.dp))
                IconButton(
                    onClick = { onExplicacionClicked(serie.tipoSerie) },
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Explicación",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (!isLocked) {
                DropdownMenu(
                    expanded = expandedTipoMenu,
                    onDismissRequest = { expandedTipoMenu = false }
                ) {
                    TipoSerie.entries.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo.titulo) },
                            onClick = {
                                expandedTipoMenu = false
                                onActualizar(
                                    pesoInput.toDoubleOrNull() ?: 0.0,
                                    repsInput.toIntOrNull() ?: 0,
                                    rpeInput.toFloatOrNull(),
                                    serie.completada,
                                    tipo
                                )
                            }
                        )
                    }
                }
            }
        }

        // Peso Lbs
        OutlinedTextField(
            value = pesoInput,
            onValueChange = { input ->
                pesoInput = input
                input.toDoubleOrNull()?.let { nuevoPeso ->
                    onActualizar(nuevoPeso, repsInput.toIntOrNull() ?: 0, rpeInput.toFloatOrNull(), serie.completada, serie.tipoSerie)
                }
            },
            enabled = !isLocked,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1.6f)
        )

        // Reps
        OutlinedTextField(
            value = repsInput,
            onValueChange = { input ->
                repsInput = input
                input.toIntOrNull()?.let { nuevasReps ->
                    onActualizar(pesoInput.toDoubleOrNull() ?: 0.0, nuevasReps, rpeInput.toFloatOrNull(), serie.completada, serie.tipoSerie)
                }
            },
            enabled = !isLocked,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1.3f)
        )

        // RPE (Opcional)
        OutlinedTextField(
            value = rpeInput,
            onValueChange = { input ->
                rpeInput = input
                val rpeVal = input.toFloatOrNull()
                onActualizar(pesoInput.toDoubleOrNull() ?: 0.0, repsInput.toIntOrNull() ?: 0, rpeVal, serie.completada, serie.tipoSerie)
            },
            enabled = !isLocked,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1.1f)
        )

        // Checkbox Completada
        Box(
            modifier = Modifier.weight(0.8f),
            contentAlignment = Alignment.Center
        ) {
            Checkbox(
                checked = serie.completada,
                onCheckedChange = { isChecked ->
                    onActualizar(
                        pesoInput.toDoubleOrNull() ?: 0.0,
                        repsInput.toIntOrNull() ?: 0,
                        rpeInput.toFloatOrNull(),
                        isChecked,
                        serie.tipoSerie
                    )
                },
                enabled = !isLocked
            )
        }

        if (!isLocked) {
            IconButton(onClick = onEliminar, modifier = Modifier.width(28.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        } else {
            Spacer(modifier = Modifier.width(28.dp))
        }
    }
}
