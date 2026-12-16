package com.example.fittrack.presentation.coach

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.fittrack.data.remote.CoachChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachScreen(
    state: CoachUiState,
    onEnviarMensaje: (String) -> Unit,
    onGuardarApiKey: (String) -> Unit,
    onLimpiarDatos: () -> Unit,
    onLimpiarError: () -> Unit,
    onVolver: () -> Unit
) {
    var inputTexto by remember { mutableStateOf("") }
    var mostrarDialogoApiKey by remember { mutableStateOf(false) }
    var mostrarDialogoLimpiar by remember { mutableStateOf(false) }
    var mostrarMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val sugerencias = remember {
        listOf(
            "Créame una rutina de 3 días",
            "¿Cómo voy en mi ciclo actual?",
            "¿En qué ejercicio ya puedo subir +5 lb?",
            "¿Qué debo cuidar en mi próximo entreno?"
        )
    }

    LaunchedEffect(state.mensajes.size) {
        if (state.mensajes.isNotEmpty()) {
            listState.animateScrollToItem(state.mensajes.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Entrenador Virtual IA")
                        Text(
                            text = "${state.totalEjerciciosContexto} ejercicios • ${state.totalSesionesContexto} sesiones conectadas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (!state.tieneApiKey) {
                        IconButton(onClick = { mostrarDialogoApiKey = true }) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "Configurar API Key gratuita",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Box {
                            IconButton(onClick = { mostrarMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opciones"
                                )
                            }
                            DropdownMenu(
                                expanded = mostrarMenu,
                                onDismissRequest = { mostrarMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Cambiar API Key") },
                                    onClick = {
                                        mostrarMenu = false
                                        mostrarDialogoApiKey = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Limpiar datos (dejar en 0)") },
                                    onClick = {
                                        mostrarMenu = false
                                        mostrarDialogoLimpiar = true
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            if (!state.tieneApiKey) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Conecta tu cuenta gratuita de Google AI Studio",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Genera una API key gratis en aistudio.google.com y pégala aquí para chatear con tu entrenador usando tu progreso real.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { mostrarDialogoApiKey = true }) {
                            Text("Agregar API Key gratis")
                        }
                    }
                }
            }

            state.mensajeError?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onLimpiarError) {
                            Text("OK")
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.mensajes, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }

                if (state.estaRespondiendo) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Analizando tu progreso...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sugerencias) { sugerencia ->
                    AssistChip(
                        onClick = { onEnviarMensaje(sugerencia) },
                        label = { Text(sugerencia, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputTexto,
                    onValueChange = { inputTexto = it },
                    placeholder = { Text("Pregúntale a tu entrenador...") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val txt = inputTexto
                        inputTexto = ""
                        onEnviarMensaje(txt)
                    },
                    enabled = inputTexto.isNotBlank() && !state.estaRespondiendo
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = if (inputTexto.isNotBlank() && !state.estaRespondiendo) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        if (mostrarDialogoApiKey) {
            ApiKeyDialog(
                apiKeyActual = state.apiKeyActual,
                onDismiss = { mostrarDialogoApiKey = false },
                onGuardar = { key ->
                    onGuardarApiKey(key)
                    mostrarDialogoApiKey = false
                }
            )
        }

        if (mostrarDialogoLimpiar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoLimpiar = false },
                title = { Text("¿Limpiar todos los datos?") },
                text = {
                    Text("Se eliminarán todas tus rutinas, sesiones, calendario, ciclos de progresión y peso corporal para dejar la app en 0. Tu API key se conservará.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            mostrarDialogoLimpiar = false
                            onLimpiarDatos()
                        }
                    ) {
                        Text("Sí, dejar en 0")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoLimpiar = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun ChatBubble(msg: CoachChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.esUsuario) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 14.dp,
                        topEnd = 14.dp,
                        bottomStart = if (msg.esUsuario) 14.dp else 4.dp,
                        bottomEnd = if (msg.esUsuario) 4.dp else 14.dp
                    )
                )
                .background(
                    if (msg.esUsuario) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = msg.texto,
                style = MaterialTheme.typography.bodyMedium,
                color = if (msg.esUsuario) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ApiKeyDialog(
    apiKeyActual: String,
    onDismiss: () -> Unit,
    onGuardar: (String) -> Unit
) {
    var keyTexto by remember { mutableStateOf(apiKeyActual) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("API Key de Gemini (Gratis)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1. Entra a aistudio.google.com con tu cuenta gratuita de Google.\n2. Crea una API key.\n3. Pégala aquí abajo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = keyTexto,
                    onValueChange = { keyTexto = it },
                    label = { Text("Gemini API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onGuardar(keyTexto) }) {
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
