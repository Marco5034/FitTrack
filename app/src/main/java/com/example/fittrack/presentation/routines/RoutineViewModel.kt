package com.example.fittrack.presentation.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.EjercicioRutina
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.repository.EjercicioRepository
import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.usecase.routine.CrearRutinaUseCase
import com.example.fittrack.domain.usecase.workout.IniciarSesionEntrenamientoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class RoutineUiState(
    val rutinas: List<Rutina> = emptyList(),
    val ejerciciosDisponibles: List<Ejercicio> = emptyList(),
    val mensajeError: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val rutinaRepository: RutinaRepository,
    private val ejercicioRepository: EjercicioRepository,
    private val crearRutinaUseCase: CrearRutinaUseCase,
    private val iniciarSesionEntrenamientoUseCase: IniciarSesionEntrenamientoUseCase
) : ViewModel() {

    private val _mensajeError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RoutineUiState> = combine(
        rutinaRepository.getRutinas(),
        ejercicioRepository.getEjercicios(),
        _mensajeError
    ) { rutinas, ejercicios, error ->
        RoutineUiState(
            rutinas = rutinas,
            ejerciciosDisponibles = ejercicios,
            mensajeError = error,
            isLoading = false
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoutineUiState(isLoading = true)
    )

    fun limpiarError() {
        _mensajeError.value = null
    }

    fun crearNuevaRutina(
        nombreRutina: String,
        descripcion: String,
        diasConEjercicios: List<Pair<String, List<Ejercicio>>>
    ) {
        viewModelScope.launch {
            try {
                val rutinaId = UUID.randomUUID().toString()
                val dias = diasConEjercicios.mapIndexed { indexDia, (nombreDia, ejerciciosList) ->
                    val diaId = UUID.randomUUID().toString()
                    val ejerciciosRutina = ejerciciosList.mapIndexed { indexEj, ej ->
                        EjercicioRutina(
                            id = UUID.randomUUID().toString(),
                            ejercicio = ej,
                            orden = indexEj + 1,
                            seriesObjetivo = 3,
                            repsMinimasObjetivo = 8,
                            repsMaximasObjetivo = 12,
                            descansoObjetivoSegundos = 90
                        )
                    }
                    DiaRutina(
                        id = diaId,
                        nombre = nombreDia,
                        orden = indexDia + 1,
                        ejercicios = ejerciciosRutina
                    )
                }

                val nuevaRutina = Rutina(
                    id = rutinaId,
                    nombre = nombreRutina,
                    descripcion = descripcion,
                    dias = dias
                )

                crearRutinaUseCase(nuevaRutina)
            } catch (e: Exception) {
                _mensajeError.value = e.message ?: "Error al crear la rutina"
            }
        }
    }

    fun iniciarEntrenamiento(
        rutinaId: String,
        diaRutinaId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                iniciarSesionEntrenamientoUseCase(rutinaId, diaRutinaId)
                onSuccess()
            } catch (e: Exception) {
                _mensajeError.value = e.message ?: "Error al iniciar el entrenamiento"
            }
        }
    }

    fun eliminarRutina(rutinaId: String) {
        viewModelScope.launch {
            rutinaRepository.deleteRutina(rutinaId)
        }
    }
}
