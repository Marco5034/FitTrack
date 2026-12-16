package com.example.fittrack.presentation.exercises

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.GrupoMuscular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseListScreen(
    state: ExerciseUiState,
    onGrupoMuscularSelected: (GrupoMuscular?) -> Unit,
    onBusquedaChanged: (String) -> Unit,
    onCrearEjercicio: (String, GrupoMuscular, Equipamiento, String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var ejercicioSeleccionado by remember { mutableStateOf<Ejercicio?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de Ejercicios") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Crear Ejercicio")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Buscador
            OutlinedTextField(
                value = state.filtroBusqueda,
                onValueChange = onBusquedaChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar ejercicio...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            // Filtro de Grupo Muscular por Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.filtroGrupoMuscular == null,
                        onClick = { onGrupoMuscularSelected(null) },
                        label = { Text("Todos") }
                    )
                }
                items(GrupoMuscular.entries.toTypedArray()) { grupo ->
                    FilterChip(
                        selected = state.filtroGrupoMuscular == grupo,
                        onClick = { onGrupoMuscularSelected(grupo) },
                        label = { Text(grupo.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lista de ejercicios
            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.ejercicios, key = { it.id }) { ejercicio ->
                    EjercicioCard(
                        ejercicio = ejercicio,
                        onClick = { ejercicioSeleccionado = ejercicio }
                    )
                }
            }
        }

        if (showDialog) {
            CrearEjercicioDialog(
                onDismiss = { showDialog = false },
                onConfirm = { nombre, grupo, equip, desc ->
                    onCrearEjercicio(nombre, grupo, equip, desc)
                    showDialog = false
                }
            )
        }

        ejercicioSeleccionado?.let { ejercicio ->
            ExerciseDetailDialog(
                ejercicio = ejercicio,
                onDismiss = { ejercicioSeleccionado = null }
            )
        }
    }
}

@Composable
fun EjercicioCard(
    ejercicio: Ejercicio,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = ejercicio.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Grupo: ${ejercicio.grupoMuscularPrincipal.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Equipo: ${ejercicio.equipamiento.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            if (ejercicio.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ejercicio.descripcion,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun ExerciseDetailDialog(
    ejercicio: Ejercicio,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ejercicio.nombre) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Grupo Muscular Principal: ${ejercicio.grupoMuscularPrincipal.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Equipamiento: ${ejercicio.equipamiento.name}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (ejercicio.descripcion.isNotBlank()) {
                    Text(
                        text = "Descripción de ejecución:\n${ejercicio.descripcion}",
                        style = MaterialTheme.typography.bodyMedium
                    )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearEjercicioDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, GrupoMuscular, Equipamiento, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var grupoMuscular by remember { mutableStateOf(GrupoMuscular.PECHO) }
    var equipamiento by remember { mutableStateOf(Equipamiento.BARRA) }
    var descripcion by remember { mutableStateOf("") }

    var expandedGrupo by remember { mutableStateOf(false) }
    var expandedEquipo by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Ejercicio Personalizado") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del Ejercicio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Selector de Grupo Muscular
                ExposedDropdownMenuBox(
                    expanded = expandedGrupo,
                    onExpandedChange = { expandedGrupo = !expandedGrupo }
                ) {
                    OutlinedTextField(
                        value = grupoMuscular.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grupo Muscular Principal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGrupo) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedGrupo,
                        onDismissRequest = { expandedGrupo = false }
                    ) {
                        GrupoMuscular.entries.forEach { grupo ->
                            DropdownMenuItem(
                                text = { Text(grupo.name) },
                                onClick = {
                                    grupoMuscular = grupo
                                    expandedGrupo = false
                                }
                            )
                        }
                    }
                }

                // Selector de Equipamiento
                ExposedDropdownMenuBox(
                    expanded = expandedEquipo,
                    onExpandedChange = { expandedEquipo = !expandedEquipo }
                ) {
                    OutlinedTextField(
                        value = equipamiento.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Equipamiento") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEquipo) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedEquipo,
                        onDismissRequest = { expandedEquipo = false }
                    ) {
                        Equipamiento.entries.forEach { equipo ->
                            DropdownMenuItem(
                                text = { Text(equipo.name) },
                                onClick = {
                                    equipamiento = equipo
                                    expandedEquipo = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción / Notas (Opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nombre.isNotBlank()) {
                        onConfirm(nombre, grupoMuscular, equipamiento, descripcion)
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
