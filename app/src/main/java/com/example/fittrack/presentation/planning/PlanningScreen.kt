package com.example.fittrack.presentation.planning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.usecase.plan.EvaluacionFinCiclo
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(
    state: PlanningUiState,
    diasSemanaOrden: List<String>,
    rutinasDisponibles: List<Rutina>,
    onAsignarRutina: (String, String, String, String, String) -> Unit,
    onLimpiarDia: (String) -> Unit,
    onIniciarEntrenamiento: (String, String) -> Unit,
    onNavegarAEntrenamiento: () -> Unit,
    onCrearOActualizarPlanProgresion: (String, Int) -> Unit,
    onSeleccionarSemanaProgresion: (Int) -> Unit,
    onActualizarConfigEjercicio: (String, Double?, Int?, Int?, Int?) -> Unit,
    onEvaluarFinDeCiclo: (Boolean, Boolean, Boolean) -> EvaluacionFinCiclo,
    onCompletarCicloEjercicio: (EjercicioProgresionItem, Boolean, Int, Int) -> Unit,
    onCambiarMesCalendario: (Int) -> Unit,
    onRotarIntercambiarDias: (String, String) -> Unit,
    onAbrirCoachIA: () -> Unit
) {
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    var diaFiltroProgresion by remember { mutableStateOf<String?>(null) }
    var verSiguienteSemanaEstimada by remember { mutableStateOf(false) }
    var diaSeleccionadoParaAsignar by remember { mutableStateOf<String?>(null) }
    var diaParaRotar by remember { mutableStateOf<String?>(null) }
    var mostrarDialogoConfigPlan by remember { mutableStateOf(false) }
    var ejercicioParaEditar by remember { mutableStateOf<EjercicioProgresionItem?>(null) }
    var ejercicioParaEvaluar by remember { mutableStateOf<EjercicioProgresionItem?>(null) }
    var ejercicioHistorial by remember { mutableStateOf<EjercicioProgresionItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Planificación") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = tabSeleccionada) {
                Tab(
                    selected = tabSeleccionada == 0,
                    onClick = { tabSeleccionada = 0 },
                    text = { Text("Calendario") },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
                )
                Tab(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    text = { Text("Progresión") },
                    icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null) }
                )
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cargando planificación e información...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (tabSeleccionada == 0) {
                CalendarioSemanalContent(
                    state = state,
                    diasSemanaOrden = diasSemanaOrden,
                    onAsignarClick = { diaSeleccionadoParaAsignar = it },
                    onRotarClick = { diaParaRotar = it },
                    onLimpiarDia = onLimpiarDia,
                    onCambiarMes = onCambiarMesCalendario,
                    onIniciarEntrenamiento = { rutinaId, diaId ->
                        onIniciarEntrenamiento(rutinaId, diaId)
                        onNavegarAEntrenamiento()
                    },
                    onVerProgresionDia = { diaNombre ->
                        diaFiltroProgresion = diaNombre
                        tabSeleccionada = 1
                    }
                )
            } else {
                ProgresionDashboardContent(
                    dashboard = state.progresionDashboard,
                    rutinasDisponibles = rutinasDisponibles,
                    diaFiltroSeleccionado = diaFiltroProgresion,
                    verSiguienteSemanaEstimada = verSiguienteSemanaEstimada,
                    onSeleccionarDiaFiltro = { diaFiltroProgresion = it },
                    onToggleSiguienteSemana = { verSiguienteSemanaEstimada = !verSiguienteSemanaEstimada },
                    onConfigurarPlanClick = { mostrarDialogoConfigPlan = true },
                    onSeleccionarSemana = onSeleccionarSemanaProgresion,
                    onEditarEjercicioClick = { ejercicioParaEditar = it },
                    onEvaluarCicloClick = { ejercicioParaEvaluar = it },
                    onVerHistorialClick = { ejercicioHistorial = it }
                )
            }
        }

        diaSeleccionadoParaAsignar?.let { dia ->
            SeleccionarRutinaDialog(
                diaSemana = dia,
                rutinas = rutinasDisponibles,
                onDismiss = { diaSeleccionadoParaAsignar = null },
                onRutinaSeleccionada = { rutinaId, diaRutinaId, rutinaNombre, diaNombre ->
                    onAsignarRutina(dia, rutinaId, diaRutinaId, rutinaNombre, diaNombre)
                    diaSeleccionadoParaAsignar = null
                }
            )
        }

        diaParaRotar?.let { diaOrigen ->
            RotarDiaDialog(
                diaOrigen = diaOrigen,
                diasSemanaOrden = diasSemanaOrden,
                diasCalendario = state.diasCalendario,
                rutinas = rutinasDisponibles,
                onDismiss = { diaParaRotar = null },
                onIntercambiarConDia = { diaDestino ->
                    onRotarIntercambiarDias(diaOrigen, diaDestino)
                    diaParaRotar = null
                },
                onCambiarPorRutina = { rutinaId, diaRutinaId, rutinaNombre, diaNombre ->
                    onAsignarRutina(diaOrigen, rutinaId, diaRutinaId, rutinaNombre, diaNombre)
                    diaParaRotar = null
                }
            )
        }

        if (mostrarDialogoConfigPlan) {
            ConfigurarPlanProgresionDialog(
                rutinas = rutinasDisponibles,
                rutinaActualId = state.progresionDashboard.planActivo?.rutinaBaseId,
                incrementoActual = state.progresionDashboard.incrementoGlobalReps,
                onDismiss = { mostrarDialogoConfigPlan = false },
                onGuardar = { rutinaId, incremento ->
                    onCrearOActualizarPlanProgresion(rutinaId, incremento)
                    mostrarDialogoConfigPlan = false
                }
            )
        }

        ejercicioParaEditar?.let { item ->
            EditarEjercicioProgresionDialog(
                item = item,
                onDismiss = { ejercicioParaEditar = null },
                onGuardar = { peso, repsBase, repsMeta, incremento ->
                    onActualizarConfigEjercicio(item.ejercicioId, peso, repsBase, repsMeta, incremento)
                    ejercicioParaEditar = null
                },
                onRestablecerAutomatico = {
                    onActualizarConfigEjercicio(item.ejercicioId, null, null, null, null)
                    ejercicioParaEditar = null
                }
            )
        }

        ejercicioParaEvaluar?.let { item ->
            EvaluarCicloDialog(
                item = item,
                onEvaluar = onEvaluarFinDeCiclo,
                onDismiss = { ejercicioParaEvaluar = null },
                onConfirmarNuevoCiclo = { subir5Lb, nuevaBaseReps, nuevaMetaReps ->
                    onCompletarCicloEjercicio(item, subir5Lb, nuevaBaseReps, nuevaMetaReps)
                    ejercicioParaEvaluar = null
                }
            )
        }

        ejercicioHistorial?.let { item ->
            HistorialCiclosDialog(
                item = item,
                onDismiss = { ejercicioHistorial = null }
            )
        }
    }
}

@Composable
private fun CalendarioSemanalContent(
    state: PlanningUiState,
    diasSemanaOrden: List<String>,
    onAsignarClick: (String) -> Unit,
    onRotarClick: (String) -> Unit,
    onLimpiarDia: (String) -> Unit,
    onCambiarMes: (Int) -> Unit,
    onIniciarEntrenamiento: (String, String) -> Unit,
    onVerProgresionDia: (String) -> Unit
) {
    val mensual = state.calendarioMensual
    var diaMesSeleccionado by remember(mensual.tituloMes) { mutableStateOf<DiaMesUi?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CalendarioMensualCard(
                mensual = mensual,
                diaSeleccionado = diaMesSeleccionado,
                onCambiarMes = onCambiarMes,
                onSelectDia = { diaMesSeleccionado = it }
            )
        }

        diaMesSeleccionado?.let { sel ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Día ${sel.numeroDia} (${sel.diaSemana})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val textoEstado = when (sel.estado) {
                            EstadoDiaCalendario.ENTRENADO -> "Entrenado ✅ • ${sel.asignacion?.rutinaNombre} (${sel.asignacion?.diaNombre})"
                            EstadoDiaCalendario.NO_ENTRENADO -> "No entrenado 🔴 • ${sel.asignacion?.rutinaNombre} (${sel.asignacion?.diaNombre})"
                            EstadoDiaCalendario.FUTURO_PLANIFICADO -> "Programado • ${sel.asignacion?.rutinaNombre} (${sel.asignacion?.diaNombre})"
                            EstadoDiaCalendario.DESCANSO -> "Día de descanso (sin rutina asignada)"
                        }
                        Text(text = textoEstado, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Text(
                text = "Asignación semanal (${state.entrenadosEstaSemanaCount}/${state.diasAsignadosCount} completados esta semana)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (state.calendarioEnVivo.isNotEmpty()) {
            items(state.calendarioEnVivo, key = { it.diaSemana }) { diaVivo ->
                DiaCalendarioCard(
                    diaSemana = "${diaVivo.diaSemana} • ${diaVivo.fechaTexto}",
                    esHoy = diaVivo.esHoy,
                    entrenadoEstaSemana = diaVivo.entrenadoEstaSemana,
                    asignacion = diaVivo.asignacion,
                    onAsignarClick = { onAsignarClick(diaVivo.diaSemana) },
                    onRotarClick = { onRotarClick(diaVivo.diaSemana) },
                    onLimpiarClick = { onLimpiarDia(diaVivo.diaSemana) },
                    onIniciarClick = onIniciarEntrenamiento,
                    onVerProgresionClick = {
                        diaVivo.asignacion?.diaNombre?.let(onVerProgresionDia)
                    }
                )
            }
        } else {
            items(diasSemanaOrden) { diaSemana ->
                val asignacion = state.diasCalendario[diaSemana]
                DiaCalendarioCard(
                    diaSemana = diaSemana,
                    esHoy = false,
                    entrenadoEstaSemana = false,
                    asignacion = asignacion,
                    onAsignarClick = { onAsignarClick(diaSemana) },
                    onRotarClick = { onRotarClick(diaSemana) },
                    onLimpiarClick = { onLimpiarDia(diaSemana) },
                    onIniciarClick = onIniciarEntrenamiento,
                    onVerProgresionClick = {
                        asignacion?.diaNombre?.let(onVerProgresionDia)
                    }
                )
            }
        }
    }
}

@Composable
private fun CalendarioMensualCard(
    mensual: CalendarioMensualUiState,
    diaSeleccionado: DiaMesUi?,
    onCambiarMes: (Int) -> Unit,
    onSelectDia: (DiaMesUi) -> Unit
) {
    val verdeEntrenado = Color(0xFF2E7D32)
    val rojoSuave = Color(0xFFE57373)
    val rojoDegradado = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFE57373).copy(alpha = 0.45f),
            Color(0xFFB71C1C).copy(alpha = 0.25f)
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onCambiarMes(-1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mes anterior")
                }
                Text(
                    text = mensual.tituloMes,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { onCambiarMes(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mes siguiente")
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "X", "J", "V", "S", "D").forEach { letra ->
                    Text(
                        text = letra,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val filas = remember(mensual.celdasMes) { mensual.celdasMes.chunked(7) }
            filas.forEach { fila ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val celda = fila.getOrNull(col)
                        if (celda == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val seleccionado = diaSeleccionado?.numeroDia == celda.numeroDia &&
                                diaSeleccionado.diaSemana == celda.diaSemana
                            val bgModifier = when (celda.estado) {
                                EstadoDiaCalendario.ENTRENADO -> Modifier.background(verdeEntrenado)
                                EstadoDiaCalendario.NO_ENTRENADO -> Modifier.background(rojoDegradado)
                                EstadoDiaCalendario.FUTURO_PLANIFICADO -> Modifier.background(MaterialTheme.colorScheme.surface)
                                EstadoDiaCalendario.DESCANSO -> Modifier
                            }
                            val borderColor = when {
                                celda.esHoy -> MaterialTheme.colorScheme.primary
                                seleccionado -> MaterialTheme.colorScheme.onSurface
                                celda.estado == EstadoDiaCalendario.NO_ENTRENADO -> rojoSuave.copy(alpha = 0.45f)
                                celda.estado == EstadoDiaCalendario.FUTURO_PLANIFICADO -> rojoSuave.copy(alpha = 0.3f)
                                else -> Color.Transparent
                            }
                            val textColor = when (celda.estado) {
                                EstadoDiaCalendario.ENTRENADO -> Color.White
                                EstadoDiaCalendario.NO_ENTRENADO -> Color(0xFFFFCDD2)
                                EstadoDiaCalendario.FUTURO_PLANIFICADO -> MaterialTheme.colorScheme.onSurface
                                EstadoDiaCalendario.DESCANSO -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .then(bgModifier)
                                    .then(
                                        if (borderColor != Color.Transparent) {
                                            Modifier.border(1.5.dp, borderColor, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onSelectDia(celda) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${celda.numeroDia}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (celda.esHoy) FontWeight.Bold else FontWeight.Medium,
                                        color = textColor
                                    )
                                    if (celda.estado == EstadoDiaCalendario.ENTRENADO) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Entrenado",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LeyendaItem(color = verdeEntrenado, texto = "Entrenado", conCheck = true)
                LeyendaItem(color = rojoSuave.copy(alpha = 0.55f), texto = "No entrenado", conCheck = false)
                LeyendaItem(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), texto = "Descanso", conCheck = false)
            }
        }
    }
}

@Composable
private fun LeyendaItem(color: Color, texto: String, conCheck: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            if (conCheck) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(9.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProgresionDashboardContent(
    dashboard: ProgresionDashboardUiState,
    rutinasDisponibles: List<Rutina>,
    diaFiltroSeleccionado: String?,
    verSiguienteSemanaEstimada: Boolean,
    onSeleccionarDiaFiltro: (String?) -> Unit,
    onToggleSiguienteSemana: () -> Unit,
    onConfigurarPlanClick: () -> Unit,
    onSeleccionarSemana: (Int) -> Unit,
    onEditarEjercicioClick: (EjercicioProgresionItem) -> Unit,
    onEvaluarCicloClick: (EjercicioProgresionItem) -> Unit,
    onVerHistorialClick: (EjercicioProgresionItem) -> Unit
) {
    val ejerciciosFiltrados = remember(dashboard.ejerciciosPlanificados, diaFiltroSeleccionado) {
        if (diaFiltroSeleccionado == null) {
            dashboard.ejerciciosPlanificados
        } else {
            dashboard.ejerciciosPlanificados.filter { it.diaNombre == diaFiltroSeleccionado }
        }
    }
    val ejerciciosAgrupados = remember(ejerciciosFiltrados) {
        ejerciciosFiltrados.groupBy { it.diaNombre }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Progresión • Ciclo de 5 Semanas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = dashboard.rutinaPlanNombre?.let {
                                    "Rutina: $it • +${dashboard.incrementoGlobalReps} reps/sem (mismo peso)"
                                } ?: "Crea una rutina para iniciar tu ciclo de 5 semanas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        if (rutinasDisponibles.isNotEmpty()) {
                            IconButton(onClick = onConfigurarPlanClick) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Configurar plan de progresión",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    if (dashboard.planActivo == null && rutinasDisponibles.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onConfigurarPlanClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Configurar Ciclo de 5 Semanas")
                        }
                    }
                }
            }
        }

        if (rutinasDisponibles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "No tienes rutinas creadas todavía. Ve a la pestaña 'Rutinas' para crear una y aquí podrás gestionar el ciclo de 5 semanas por ejercicio.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            return@LazyColumn
        }

        item {
            DashboardKpiCard(
                modifier = Modifier.fillMaxWidth(),
                titulo = "Semana del Ciclo",
                valor = "Semana ${dashboard.semanaSeleccionada} / 5",
                subtitulo = if (dashboard.semanaSeleccionada == 5) {
                    "Evaluación de fin de ciclo • ${dashboard.ejerciciosCumplidosCount}/${dashboard.ejerciciosPlanificados.size} metas cumplidas"
                } else {
                    "${dashboard.ejerciciosCumplidosCount}/${dashboard.ejerciciosPlanificados.size} metas cumplidas esta semana"
                }
            )
        }

        item {
            Text(
                text = "Progreso semanal del ciclo",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items((1..5).toList()) { semana ->
                    FilterChip(
                        selected = semana == dashboard.semanaSeleccionada,
                        onClick = { onSeleccionarSemana(semana) },
                        label = {
                            Text(if (semana == 5) "S5 (Evaluar)" else "Semana $semana")
                        }
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onToggleSiguienteSemana,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (verSiguienteSemanaEstimada) {
                        "Ocultar proyección de siguiente semana"
                    } else if (dashboard.semanaSeleccionada < 5) {
                        "Ver progresión estimada Semana ${dashboard.semanaSeleccionada + 1}"
                    } else {
                        "Ver evaluación estimada siguiente ciclo"
                    }
                )
            }
        }

        if (dashboard.diasFiltro.isNotEmpty()) {
            item {
                Text(
                    text = "Filtrar por día / entrenamiento",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = diaFiltroSeleccionado == null,
                            onClick = { onSeleccionarDiaFiltro(null) },
                            label = { Text("Todos (${dashboard.diasFiltro.size} días)") }
                        )
                    }
                    items(dashboard.diasFiltro) { dia ->
                        FilterChip(
                            selected = diaFiltroSeleccionado == dia,
                            onClick = { onSeleccionarDiaFiltro(dia) },
                            label = { Text(dia) }
                        )
                    }
                }
            }
        }

        if (ejerciciosAgrupados.isEmpty()) {
            item {
                Text(
                    text = "La rutina seleccionada no tiene ejercicios asignados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            ejerciciosAgrupados.forEach { (diaNombre, listaDia) ->
                item(key = "header_$diaNombre") {
                    Text(
                        text = diaNombre,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(
                    items = listaDia,
                    key = { "${it.diaNombre}_${it.ejercicioId}" }
                ) { item ->
                    EjercicioProgresionCard(
                        item = item,
                        semanaSeleccionada = dashboard.semanaSeleccionada,
                        verSiguienteSemanaEstimada = verSiguienteSemanaEstimada,
                        onEditarClick = { onEditarEjercicioClick(item) },
                        onEvaluarCicloClick = { onEvaluarCicloClick(item) },
                        onVerHistorialClick = { onVerHistorialClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    modifier: Modifier = Modifier,
    titulo: String,
    valor: String,
    subtitulo: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EjercicioProgresionCard(
    item: EjercicioProgresionItem,
    semanaSeleccionada: Int,
    verSiguienteSemanaEstimada: Boolean,
    onEditarClick: () -> Unit,
    onEvaluarCicloClick: () -> Unit,
    onVerHistorialClick: () -> Unit
) {
    val obj = item.objetivo
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.ejercicioNombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Ciclo ${item.numeroCiclo} • +${item.incrementoReps} reps/sem • Meta: ${item.repsMetaCiclo} reps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEditarClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar ejercicio")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Objetivo Semana $semanaSeleccionada",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val pesoTexto = if (item.pesoBaseLbs > 0.0) {
                        " con ${formatearPeso(item.pesoBaseLbs)} lb"
                    } else {
                        " (sin peso)"
                    }
                    Text(
                        text = "${item.seriesObjetivo} series × ${obj.repsObjetivo} reps$pesoTexto",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (obj.metaSemanaCumplida) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Meta cumplida",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Cumplida",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else if (obj.ultimasRepsRegistradas != null) {
                    Text(
                        text = "Último: ${obj.ultimasRepsRegistradas} reps",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (verSiguienteSemanaEstimada) {
                Spacer(modifier = Modifier.height(8.dp))
                val sig = item.objetivoSiguienteSemana
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (sig != null) {
                        val deltaReps = sig.repsObjetivo - obj.repsObjetivo
                        val textoDelta = if (deltaReps > 0) " (+$deltaReps reps)" else " (Meta alcanzada)"
                        val pesoSig = if (item.pesoBaseLbs > 0.0) " con ${formatearPeso(item.pesoBaseLbs)} lb" else ""
                        Text(
                            text = "Estimado S${sig.numeroSemana}: ${item.seriesObjetivo} series × ${sig.repsObjetivo} reps$pesoSig$textoDelta",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        Text(
                            text = "Fin de ciclo S5: si cumples meta, técnica y sesiones, se evalúa subir +5 lb (${formatearPeso(item.pesoBaseLbs + 5.0)} lb).",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                obj.proyeccionPorSemana.forEach { (semana, reps) ->
                    val esActual = semana == semanaSeleccionada
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (esActual) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "S$semana: $reps",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal,
                            color = if (esActual) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (semanaSeleccionada == 5) {
                    Button(
                        onClick = onEvaluarCicloClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Evaluar Ciclo")
                    }
                } else {
                    OutlinedButton(
                        onClick = onEvaluarCicloClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Evaluar")
                    }
                }

                if (item.historialCiclos.isNotEmpty()) {
                    OutlinedButton(onClick = onVerHistorialClick) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${item.historialCiclos.size}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfigurarPlanProgresionDialog(
    rutinas: List<Rutina>,
    rutinaActualId: String?,
    incrementoActual: Int,
    onDismiss: () -> Unit,
    onGuardar: (String, Int) -> Unit
) {
    var rutinaIdSeleccionada by remember {
        mutableStateOf(rutinaActualId ?: rutinas.firstOrNull()?.id.orEmpty())
    }
    var incrementoReps by remember { mutableIntStateOf(incrementoActual.coerceIn(1, 5)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configurar Ciclo de 5 Semanas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Cada ejercicio seguirá un ciclo individual de 5 semanas aumentando repeticiones con el mismo peso. Al final se evaluará si subir +5 lb.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Rutina base", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(rutinas) { rutina ->
                        FilterChip(
                            selected = rutina.id == rutinaIdSeleccionada,
                            onClick = { rutinaIdSeleccionada = rutina.id },
                            label = { Text(rutina.nombre) }
                        )
                    }
                }

                Text("Incremento semanal base", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3).forEach { inc ->
                        FilterChip(
                            selected = incrementoReps == inc,
                            onClick = { incrementoReps = inc },
                            label = { Text("+$inc reps") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (rutinaIdSeleccionada.isNotBlank()) {
                        onGuardar(rutinaIdSeleccionada, incrementoReps)
                    }
                }
            ) {
                Text("Guardar Ciclo")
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
private fun EditarEjercicioProgresionDialog(
    item: EjercicioProgresionItem,
    onDismiss: () -> Unit,
    onGuardar: (Double?, Int?, Int?, Int?) -> Unit,
    onRestablecerAutomatico: () -> Unit
) {
    var pesoTexto by remember {
        mutableStateOf(if (item.pesoBaseLbs > 0.0) formatearPeso(item.pesoBaseLbs) else "")
    }
    var repsBaseTexto by remember { mutableStateOf(item.repsBaseSemana1.toString()) }
    var repsMetaTexto by remember { mutableStateOf(item.repsMetaCiclo.toString()) }
    var incrementoTexto by remember { mutableStateOf(item.incrementoReps.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${item.ejercicioNombre} (Ciclo ${item.numeroCiclo})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Configura las repeticiones iniciales, meta del ciclo y el peso fijo para estas 5 semanas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pesoTexto,
                    onValueChange = { pesoTexto = it },
                    label = { Text("Peso del ciclo (lb)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repsBaseTexto,
                    onValueChange = { repsBaseTexto = it },
                    label = { Text("Reps iniciales (Semana 1)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repsMetaTexto,
                    onValueChange = { repsMetaTexto = it },
                    label = { Text("Meta de reps del ciclo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = incrementoTexto,
                    onValueChange = { incrementoTexto = it },
                    label = { Text("Incremento semanal (+reps)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = onRestablecerAutomatico) {
                    Text("Usar valores automáticos del historial")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val peso = pesoTexto.toDoubleOrNull()?.coerceAtLeast(0.0)
                    val reps = repsBaseTexto.toIntOrNull()?.coerceAtLeast(1)
                    val meta = repsMetaTexto.toIntOrNull()?.coerceAtLeast(reps ?: 1)
                    val inc = incrementoTexto.toIntOrNull()?.coerceIn(0, 10)
                    onGuardar(peso, reps, meta, inc)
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
private fun EvaluarCicloDialog(
    item: EjercicioProgresionItem,
    onEvaluar: (Boolean, Boolean, Boolean) -> EvaluacionFinCiclo,
    onDismiss: () -> Unit,
    onConfirmarNuevoCiclo: (Boolean, Int, Int) -> Unit
) {
    var metaAlcanzada by remember { mutableStateOf(item.objetivo.metaCicloAlcanzada) }
    var tecnicaAdecuada by remember { mutableStateOf(true) }
    var sesionesCompletadas by remember { mutableStateOf(true) }

    val evaluacion = onEvaluar(metaAlcanzada, tecnicaAdecuada, sesionesCompletadas)
    var subirPeso5Lb by remember(evaluacion.recomiendaSubirPeso) {
        mutableStateOf(evaluacion.recomiendaSubirPeso)
    }

    val baseSugerida = if (subirPeso5Lb) {
        (item.repsBaseSemana1).coerceAtLeast(6)
    } else {
        item.repsBaseSemana1
    }
    var nuevaBaseTexto by remember(subirPeso5Lb) { mutableStateOf(baseSugerida.toString()) }
    var nuevaMetaTexto by remember { mutableStateOf(item.repsMetaCiclo.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Evaluación Ciclo ${item.numeroCiclo}: ${item.ejercicioNombre}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Peso actual: ${formatearPeso(item.pesoBaseLbs)} lb • Meta: ${item.repsMetaCiclo} reps",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = metaAlcanzada, onCheckedChange = { metaAlcanzada = it })
                    Text("Alcancé la meta de repeticiones", style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = tecnicaAdecuada, onCheckedChange = { tecnicaAdecuada = it })
                    Text("Mantuve técnica adecuada", style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sesionesCompletadas, onCheckedChange = { sesionesCompletadas = it })
                    Text("Completé las sesiones del ciclo", style = MaterialTheme.typography.bodyMedium)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (evaluacion.recomiendaSubirPeso) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(10.dp)
                ) {
                    Text(
                        text = evaluacion.motivoRecomendacion,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (evaluacion.recomiendaSubirPeso) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = subirPeso5Lb,
                            onClick = { subirPeso5Lb = true },
                            label = { Text("Subir +5 lb (${formatearPeso(item.pesoBaseLbs + 5.0)} lb)") }
                        )
                        FilterChip(
                            selected = !subirPeso5Lb,
                            onClick = { subirPeso5Lb = false },
                            label = { Text("Mantener peso") }
                        )
                    }
                }

                OutlinedTextField(
                    value = nuevaBaseTexto,
                    onValueChange = { nuevaBaseTexto = it },
                    label = { Text("Nueva base de reps (Ciclo ${item.numeroCiclo + 1})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevaMetaTexto,
                    onValueChange = { nuevaMetaTexto = it },
                    label = { Text("Meta de reps (Ciclo ${item.numeroCiclo + 1})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = nuevaBaseTexto.toIntOrNull()?.coerceAtLeast(1) ?: item.repsBaseSemana1
                    val meta = nuevaMetaTexto.toIntOrNull()?.coerceAtLeast(base) ?: item.repsMetaCiclo
                    val aplicaSubida = evaluacion.recomiendaSubirPeso && subirPeso5Lb
                    onConfirmarNuevoCiclo(aplicaSubida, base, meta)
                }
            ) {
                Text("Iniciar Ciclo ${item.numeroCiclo + 1}")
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
private fun HistorialCiclosDialog(
    item: EjercicioProgresionItem,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Historial de Ciclos: ${item.ejercicioNombre}") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(item.historialCiclos) { reg ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Ciclo ${reg.numeroCiclo} • ${formatearPeso(reg.pesoLbs)} lb",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Base ${reg.repsIniciales} → Meta ${reg.repsMeta} reps (Logrado: ${reg.repsLogradas} reps)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = if (reg.subioPeso) "Resultado: Subió +5 lb" else "Resultado: Mantuvo peso",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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

private fun formatearPeso(peso: Double): String {
    return if (peso % 1.0 == 0.0) {
        peso.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", peso)
    }
}

@Composable
fun DiaCalendarioCard(
    diaSemana: String,
    esHoy: Boolean,
    entrenadoEstaSemana: Boolean,
    asignacion: com.example.fittrack.data.local.database.entity.CalendarioDiaEntity?,
    onAsignarClick: () -> Unit,
    onRotarClick: () -> Unit,
    onLimpiarClick: () -> Unit,
    onIniciarClick: (String, String) -> Unit,
    onVerProgresionClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (esHoy) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = diaSemana,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (esHoy) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (esHoy) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "HOY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (entrenadoEstaSemana) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Entrenado",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (asignacion?.rutinaNombre != null) {
                    IconButton(onClick = onRotarClick) {
                        Icon(
                            Icons.Default.SwapHoriz,
                            contentDescription = "Rotar rutina",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onLimpiarClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Quitar rutina", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (asignacion?.rutinaNombre != null) {
                Text(
                    text = "Rutina: ${asignacion.rutinaNombre}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Día: ${asignacion.diaNombre} • " +
                        if (entrenadoEstaSemana) "Entrenado esta semana" else "Pendiente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (asignacion.rutinaId != null && asignacion.diaRutinaId != null) {
                            onIniciarClick(asignacion.rutinaId, asignacion.diaRutinaId)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Entrenar")
                }
            } else {
                Text(
                    text = "Día de descanso o sin rutina asignada",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onAsignarClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Asignar Rutina")
                }
            }
        }
    }
}

@Composable
fun SeleccionarRutinaDialog(
    diaSemana: String,
    rutinas: List<Rutina>,
    onDismiss: () -> Unit,
    onRutinaSeleccionada: (String, String, String, String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Asignar Rutina para el $diaSemana") },
        text = {
            if (rutinas.isEmpty()) {
                Text("No tienes rutinas creadas. Ve a la pestaña 'Rutinas' para crear una primero.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(rutinas) { rutina ->
                        Column {
                            Text(
                                text = rutina.nombre,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            rutina.dias.forEach { dia ->
                                OutlinedButton(
                                    onClick = {
                                        onRutinaSeleccionada(rutina.id, dia.id, rutina.nombre, dia.nombre)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp)
                                ) {
                                    Text(dia.nombre)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun RotarDiaDialog(
    diaOrigen: String,
    diasSemanaOrden: List<String>,
    diasCalendario: Map<String, com.example.fittrack.data.local.database.entity.CalendarioDiaEntity>,
    rutinas: List<Rutina>,
    onDismiss: () -> Unit,
    onIntercambiarConDia: (String) -> Unit,
    onCambiarPorRutina: (String, String, String, String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rotar rutina del $diaOrigen") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Intercambiar con otro día de la semana (ej. por molestia muscular):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(diasSemanaOrden.filter { it != diaOrigen }) { diaDestino ->
                    val asig = diasCalendario[diaDestino]
                    val detalle = if (asig?.rutinaNombre != null) {
                        "${asig.rutinaNombre} (${asig.diaNombre})"
                    } else {
                        "Descanso"
                    }
                    OutlinedButton(
                        onClick = { onIntercambiarConDia(diaDestino) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("$diaDestino: $detalle")
                    }
                }

                if (rutinas.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "O cambiar por otro bloque/rutina:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(rutinas) { rutina ->
                        Column {
                            Text(
                                text = rutina.nombre,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            rutina.dias.forEach { dia ->
                                TextButton(
                                    onClick = {
                                        onCambiarPorRutina(rutina.id, dia.id, rutina.nombre, dia.nombre)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cambiar a: ${dia.nombre}")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
