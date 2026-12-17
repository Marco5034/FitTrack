package com.example.fittrack.presentation.routines

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.Rutina

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineListScreen(
    state: RoutineUiState,
    onCrearRutina: (String, String, List<Pair<String, List<Ejercicio>>>) -> Unit,
    onEditarRutina: (Rutina, String, String, Map<String, String>) -> Unit,
    onEliminarEjercicioDeDia: (Rutina, String, String) -> Unit,
    onAgregarEjercicioADia: (Rutina, String, Ejercicio?, String, Int, Int, Int) -> Unit,
    onIniciarEntrenamiento: (String, String) -> Unit,
    onEliminarRutina: (String) -> Unit,
    onNavegarAEntrenamiento: () -> Unit,
    onLimpiarError: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var rutinaAEditar by remember { mutableStateOf<Rutina?>(null) }
    var rutinaAEliminar by remember { mutableStateOf<Rutina?>(null) }
    var diaDetalleSeleccionado by remember { mutableStateOf<Pair<String, String>?>(null) }
    var mostrarAgregarEjercicioDialog by remember { mutableStateOf(false) }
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
                        onVerDetalleDia = { diaId ->
                            diaDetalleSeleccionado = rutina.id to diaId
                        },
                        onEditarRutina = { rutinaAEditar = rutina },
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

        rutinaAEditar?.let { rutina ->
            EditarRutinaDialog(
                rutina = rutina,
                onDismiss = { rutinaAEditar = null },
                onGuardar = { nuevoNombre, nuevaDesc, nuevosNombresDias ->
                    onEditarRutina(rutina, nuevoNombre, nuevaDesc, nuevosNombresDias)
                    rutinaAEditar = null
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

        diaDetalleSeleccionado?.let { (rutinaId, diaId) ->
            val rutinaActual = state.rutinas.find { it.id == rutinaId }
            val diaActual = rutinaActual?.dias?.find { it.id == diaId }
            if (rutinaActual != null && diaActual != null) {
                DetalleDiaDialog(
                    rutina = rutinaActual,
                    dia = diaActual,
                    onDismiss = { diaDetalleSeleccionado = null },
                    onEliminarEjercicio = { ejRutinaId ->
                        onEliminarEjercicioDeDia(rutinaActual, diaActual.id, ejRutinaId)
                    },
                    onAgregarEjercicioClick = {
                        mostrarAgregarEjercicioDialog = true
                    }
                )

                if (mostrarAgregarEjercicioDialog) {
                    AgregarEjercicioADiaDialog(
                        ejerciciosDisponibles = state.ejerciciosDisponibles,
                        onDismiss = { mostrarAgregarEjercicioDialog = false },
                        onAgregar = { ejExistente, nombreCustom, series, repsMin, repsMax ->
                            onAgregarEjercicioADia(
                                rutinaActual,
                                diaActual.id,
                                ejExistente,
                                nombreCustom,
                                series,
                                repsMin,
                                repsMax
                            )
                            mostrarAgregarEjercicioDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RutinaCard(
    rutina: Rutina,
    onIniciarDia: (String) -> Unit,
    onVerDetalleDia: (String) -> Unit,
    onEditarRutina: () -> Unit,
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
                IconButton(onClick = onEditarRutina) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar Rutina")
                }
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
                DiaRutinaItem(
                    dia = dia,
                    onIniciarDia = { onIniciarDia(dia.id) },
                    onVerDetalle = { onVerDetalleDia(dia.id) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun DiaRutinaItem(
    dia: DiaRutina,
    onIniciarDia: () -> Unit,
    onVerDetalle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onVerDetalle() },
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
                    text = "${dia.ejercicios.size} ejercicios • Toca para ver/editar",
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

@Composable
fun EditarRutinaDialog(
    rutina: Rutina,
    onDismiss: () -> Unit,
    onGuardar: (String, String, Map<String, String>) -> Unit
) {
    var nombreRutina by remember(rutina.id) { mutableStateOf(rutina.nombre) }
    var descripcion by remember(rutina.id) { mutableStateOf(rutina.descripcion) }
    val nombresDias = remember(rutina.id) {
        mutableStateMapOf<String, String>().apply {
            rutina.dias.forEach { put(it.id, it.nombre) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Rutina") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = nombreRutina,
                        onValueChange = { nombreRutina = it },
                        label = { Text("Nombre de la rutina") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (rutina.dias.isNotEmpty()) {
                    item {
                        Text(
                            text = "Nombres de los días",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    items(rutina.dias, key = { it.id }) { dia ->
                        OutlinedTextField(
                            value = nombresDias[dia.id].orEmpty(),
                            onValueChange = { nombresDias[dia.id] = it },
                            label = { Text("Día ${dia.orden}") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombreRutina.isNotBlank()) {
                        onGuardar(nombreRutina, descripcion, nombresDias.toMap())
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun DetalleDiaDialog(
    rutina: Rutina,
    dia: DiaRutina,
    onDismiss: () -> Unit,
    onEliminarEjercicio: (String) -> Unit,
    onAgregarEjercicioClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(dia.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = rutina.nombre,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (dia.ejercicios.isEmpty()) {
                    Text(
                        text = "Este día no tiene ejercicios todavía.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(dia.ejercicios, key = { it.id }) { ejRutina ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ejRutina.ejercicio.nombre,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${ejRutina.seriesObjetivo} series × ${ejRutina.repsMinimasObjetivo}-${ejRutina.repsMaximasObjetivo} reps",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onEliminarEjercicio(ejRutina.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar ejercicio",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onAgregarEjercicioClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar ejercicio")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun AgregarEjercicioADiaDialog(
    ejerciciosDisponibles: List<Ejercicio>,
    onDismiss: () -> Unit,
    onAgregar: (Ejercicio?, String, Int, Int, Int) -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var ejercicioSeleccionado by remember { mutableStateOf<Ejercicio?>(null) }
    var nombrePersonalizado by remember { mutableStateOf("") }
    var seriesTexto by remember { mutableStateOf("3") }
    var repsMinTexto by remember { mutableStateOf("8") }
    var repsMaxTexto by remember { mutableStateOf("12") }

    val filtrados = remember(ejerciciosDisponibles, busqueda) {
        if (busqueda.isBlank()) ejerciciosDisponibles
        else ejerciciosDisponibles.filter { it.nombre.contains(busqueda, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar ejercicio al día") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = {
                        busqueda = it
                        ejercicioSeleccionado = null
                    },
                    label = { Text("Buscar ejercicio en catálogo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtrados, key = { it.id }) { ej ->
                        val seleccionado = ejercicioSeleccionado?.id == ej.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    ejercicioSeleccionado = ej
                                    nombrePersonalizado = ""
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = seleccionado,
                                onCheckedChange = {
                                    ejercicioSeleccionado = if (it) ej else null
                                    if (it) nombrePersonalizado = ""
                                }
                            )
                            Text(
                                text = ej.nombre,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nombrePersonalizado,
                    onValueChange = {
                        nombrePersonalizado = it
                        if (it.isNotBlank()) ejercicioSeleccionado = null
                    },
                    label = { Text("O escribe un ejercicio nuevo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = seriesTexto,
                        onValueChange = { seriesTexto = it },
                        label = { Text("Series") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repsMinTexto,
                        onValueChange = { repsMinTexto = it },
                        label = { Text("Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repsMaxTexto,
                        onValueChange = { repsMaxTexto = it },
                        label = { Text("Max") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val series = seriesTexto.toIntOrNull() ?: 3
                    val rMin = repsMinTexto.toIntOrNull() ?: 8
                    val rMax = repsMaxTexto.toIntOrNull() ?: 12
                    if (ejercicioSeleccionado != null || nombrePersonalizado.isNotBlank()) {
                        onAgregar(ejercicioSeleccionado, nombrePersonalizado, series, rMin, rMax)
                    }
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
