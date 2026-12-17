package com.example.fittrack.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fittrack.presentation.analytics.AnalyticsScreen
import com.example.fittrack.presentation.analytics.AnalyticsViewModel
import com.example.fittrack.presentation.coach.CoachScreen
import com.example.fittrack.presentation.coach.CoachViewModel
import com.example.fittrack.presentation.exercises.ExerciseListScreen
import com.example.fittrack.presentation.exercises.ExerciseViewModel
import com.example.fittrack.presentation.history.HistoryScreen
import com.example.fittrack.presentation.history.HistoryViewModel
import com.example.fittrack.presentation.planning.PlanningScreen
import com.example.fittrack.presentation.planning.PlanningViewModel
import com.example.fittrack.presentation.routines.RoutineListScreen
import com.example.fittrack.presentation.routines.RoutineViewModel
import com.example.fittrack.presentation.workout.ActiveWorkoutScreen
import com.example.fittrack.presentation.workout.ActiveWorkoutViewModel

@Composable
fun FitTrackApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isCoachScreen = currentRoute?.contains("Coach") == true
    var isTransitionLoading by remember { mutableStateOf(true) }

    LaunchedEffect(currentRoute) {
        isTransitionLoading = true
        delay(5000)
        isTransitionLoading = false
    }

    Scaffold(
        bottomBar = {
            if (!isCoachScreen) {
                NavigationBar {
                    BottomNavItem.entries.forEach { item ->
                        val routeName = item.route::class.simpleName ?: ""
                        val selected = currentDestination?.route?.contains(routeName) == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Planning,
                modifier = Modifier.fillMaxSize()
            ) {
            composable<Screen.Routines> {
                val viewModel: RoutineViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                RoutineListScreen(
                    state = state,
                    onCrearRutina = viewModel::crearNuevaRutina,
                    onEditarRutina = viewModel::editarDetallesRutina,
                    onEliminarEjercicioDeDia = viewModel::eliminarEjercicioDeDia,
                    onAgregarEjercicioADia = viewModel::agregarEjercicioADia,
                    onIniciarEntrenamiento = { rutinaId, diaId ->
                        viewModel.iniciarEntrenamiento(rutinaId, diaId) {
                            navController.navigate(Screen.ActiveWorkout) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                            }
                        }
                    },
                    onEliminarRutina = viewModel::eliminarRutina,
                    onNavegarAEntrenamiento = {
                        navController.navigate(Screen.ActiveWorkout) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onLimpiarError = viewModel::limpiarError
                )
            }

            composable<Screen.Exercises> {
                val viewModel: ExerciseViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                ExerciseListScreen(
                    state = state,
                    onGrupoMuscularSelected = viewModel::onGrupoMuscularSelected,
                    onBusquedaChanged = viewModel::onBusquedaChanged,
                    onCrearEjercicio = viewModel::crearEjercicioPersonalizado
                )
            }

            composable<Screen.Planning> {
                val viewModel: PlanningViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                PlanningScreen(
                    state = state,
                    diasSemanaOrden = viewModel.diasSemanaOrden,
                    rutinasDisponibles = state.rutinasDisponibles,
                    onAsignarRutina = viewModel::asignarRutinaADia,
                    onLimpiarDia = viewModel::limpiarDia,
                    onIniciarEntrenamiento = { rutinaId, diaId ->
                        viewModel.iniciarEntrenamiento(rutinaId, diaId) {
                            navController.navigate(Screen.ActiveWorkout) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                            }
                        }
                    },
                    onNavegarAEntrenamiento = {
                        navController.navigate(Screen.ActiveWorkout) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onCrearOActualizarPlanProgresion = viewModel::crearOActualizarPlanProgresion,
                    onSeleccionarSemanaProgresion = viewModel::seleccionarSemanaProgresion,
                    onActualizarConfigEjercicio = viewModel::actualizarConfigEjercicio,
                    onEvaluarFinDeCiclo = viewModel::evaluarFinDeCiclo,
                    onCompletarCicloEjercicio = viewModel::completarCicloEjercicio,
                    onCambiarMesCalendario = viewModel::cambiarMesCalendario,
                    onRotarIntercambiarDias = viewModel::rotarIntercambiarDias,
                    onAbrirCoachIA = {
                        navController.navigate(Screen.Coach) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<Screen.ActiveWorkout> {
                val viewModel: ActiveWorkoutViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                ActiveWorkoutScreen(
                    state = state,
                    onActualizarSerie = viewModel::actualizarSerie,
                    onAgregarSerie = viewModel::agregarSerie,
                    onEliminarSerie = viewModel::eliminarSerie,
                    onFinalizarEntrenamiento = viewModel::finalizarEntrenamiento,
                    onCancelarEntrenamiento = viewModel::cancelarEntrenamiento,
                    onMostrarExplicacion = viewModel::mostrarExplicacionTipoSerie,
                    onStartTimer = viewModel::iniciarDescanso,
                    onPauseTimer = viewModel::pausarDescanso,
                    onResumeTimer = viewModel::reanudarDescanso,
                    onResetTimer = viewModel::reiniciarDescanso,
                    onAddSeconds = viewModel::agregarSegundosDescanso,
                    onRefrescar = viewModel::refrescar,
                    onCambiarIndex = viewModel::cambiarIndiceEjercicio,
                    onBloquearEjercicio = viewModel::bloquearEjercicio,
                    onDesbloquearEjercicio = viewModel::desbloquearEjercicio,
                    onIrARutinas = {
                        navController.navigate(Screen.Routines) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavegarAHistorial = {
                        navController.navigate(Screen.History) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<Screen.History> {
                val viewModel: HistoryViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                HistoryScreen(state = state)
            }

            composable<Screen.Analytics> {
                val viewModel: AnalyticsViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                AnalyticsScreen(
                    state = state,
                    onAbrirCoachIA = {
                        navController.navigate(Screen.Coach) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<Screen.Coach> {
                val viewModel: CoachViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                CoachScreen(
                    state = state,
                    onEnviarMensaje = viewModel::enviarMensaje,
                    onGuardarApiKey = viewModel::guardarApiKey,
                    onNuevaConversacion = viewModel::nuevaConversacion,
                    onAbrirConversacion = viewModel::abrirConversacion,
                    onVolverALista = viewModel::volverAListaConversaciones,
                    onEliminarConversacion = viewModel::eliminarConversacion,
                    onLimpiarError = viewModel::limpiarError,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

            if (isTransitionLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cargando información...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
