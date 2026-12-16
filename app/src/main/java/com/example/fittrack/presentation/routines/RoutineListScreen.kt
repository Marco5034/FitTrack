package com.example.fittrack.presentation.routines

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.Rutina

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineListScreen(
    state: RoutineUiState,
    onCrearRutina: (String, String, List<Pair<String, List<Ejercicio>>>) -> Unit,
    onIniciarEntrenamiento: (String, String) -> Unit,
    onEliminarRutina: (String) -> Unit,
    onNavegarAEntrenamiento: () -> Unit,
    onLimpiarError: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var rutinaAEliminar by remember { mutableStateOf<Rutina?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.mensajeError) {
        state.mensajeError?.let { errorMsg ->
            snackbarHostState.showSnackbar(errorMsg)
            onLimpiarError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mis Rutinas") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Crear Rutina")
            }
        }
    ) { innerPadding ->
        if (state.rutinas.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Aún no tienes rutinas creadas.",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Presiona el botón + para crear tu primera rutina personalizada con sus días y ejercicios.",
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
                items(state.rutinas, key = { it.id }) { rutina ->
                    RutinaCard(
                        rutina = rutina,
                        onIniciarDia = { diaId ->
                            onIniciarEntrenamiento(rutina.id, diaId)
                            onNavegarAEntrenamiento()
                        },
                        onEliminarRutina = { rutinaAEliminar = rutina }
                    )
                }
            }
        }

        if (showDialog) {
            CrearRutinaDialog(
                ejerciciosDisponibles = state.ejerciciosDisponibles,
                onDismiss = { showDialog = false },
                onConfirm = { nombre, desc, dias ->
                    onCrearRutina(nombre, desc, dias)
                    showDialog = false
                }
            )
        }

        rutinaAEliminar?.let { rutina ->
            AlertDialog(
                onDismissRequest = { rutinaAEliminar = null },
                title = { Text("¿Eliminar rutina?") },
                text = {
                    Text("¿Estás seguro de que deseas eliminar la rutina \"${rutina.nombre}\"? Esta acción no se puede deshacer.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onEliminarRutina(rutina.id)
                            rutinaAEliminar = null
                        }
                    ) {
                        Text("Sí, eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { rutinaAEliminar = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun RutinaCard(
    rutina: Rutina,
    onIniciarDia: (String) -> Unit,
    onEliminarRutina: () -> Unit
) {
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
                    text = rutina.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEliminarRutina) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar Rutina", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (rutina.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = rutina.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Días de entrenamiento:",
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            rutina.dias.forEach { dia ->
                DiaRutinaItem(dia = dia, onIniciarDia = { onIniciarDia(dia.id) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun DiaRutinaItem(
    dia: DiaRutina,
    onIniciarDia: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dia.nombre,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${dia.ejercicios.size} ejercicios programados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Button(onClick = onIniciarDia) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.padding(2.dp))
                Text("Entrenar")
            }
        }
    }
}

@Composable
fun CrearRutinaDialog(
    ejerciciosDisponibles: List<Ejercicio>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, List<Pair<String, List<Ejercicio>>>) -> Unit
) {
    var nombreRutina by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    var nombreDiaInput by remember { mutableStateOf("Día 1") }
    val ejerciciosSeleccionados = remember { mutableStateListOf<Ejercicio>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Rutina de Entrenamiento") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombreRutina,
                    onValueChange = { nombreRutina = it },
                    label = { Text("Nombre de la Rutina (ej. Push Pull Legs)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción / Objetivo") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Configurar Primer Día:", style = MaterialTheme.typography.titleSmall)

                OutlinedTextField(
                    value = nombreDiaInput,
                    onValueChange = { nombreDiaInput = it },
                    label = { Text("Nombre del Día (ej. Día A: Pecho/Tríceps)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Seleccionar Ejercicios para este día:", style = MaterialTheme.typography.bodySmall)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    items(ejerciciosDisponibles) { ej ->
                        val selected = ejerciciosSeleccionados.contains(ej)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) ejerciciosSeleccionados.add(ej)
                                    else ejerciciosSeleccionados.remove(ej)
                                }
                            )
                            Text(text = "${ej.nombre} (${ej.grupoMuscularPrincipal.name})")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nombreRutina.isNotBlank() && nombreDiaInput.isNotBlank()) {
                        val diasList = listOf(nombreDiaInput to ejerciciosSeleccionados.toList())
                        onConfirm(nombreRutina, descripcion, diasList)
                    }
                }
            ) {
                Text("Crear Rutina")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
