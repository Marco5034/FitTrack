package com.example.fittrack.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.domain.model.Descanso
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.EstadoDescanso
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.model.TipoSerie
import com.example.fittrack.domain.repository.EjercicioRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import com.example.fittrack.domain.usecase.analytics.CalcularVolumenTotalSesionUseCase
import com.example.fittrack.domain.usecase.workout.CancelarSesionUseCase
import com.example.fittrack.domain.usecase.workout.FinalizarSesionUseCase
import com.example.fittrack.domain.usecase.workout.RegistrarSerieUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ActiveWorkoutUiState(
    val sesionActiva: SesionEntrenamiento? = null,
    val ejerciciosMap: Map<String, Ejercicio> = emptyMap(),
    val tonelajeTotalLbs: Double = 0.0,
    val descanso: Descanso = Descanso(duracionObjetivoSegundos = 90, tiempoRestanteSegundos = 0, estado = EstadoDescanso.DETENIDO),
    val explicacionTipoSerie: TipoSerie? = null,
    val ejercicioActualIndex: Int = 0,
    val ejerciciosBloqueados: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false
)

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@HiltViewModel
class ActiveWorkoutViewModel @Inject constructor(
    private val sesionRepository: SesionEntrenamientoRepository,
    private val ejercicioRepository: EjercicioRepository,
    private val registrarSerieUseCase: RegistrarSerieUseCase,
    private val finalizarSesionUseCase: FinalizarSesionUseCase,
    private val cancelarSesionUseCase: CancelarSesionUseCase,
    private val calcularVolumenTotalSesionUseCase: CalcularVolumenTotalSesionUseCase
) : ViewModel() {

    private val _descanso = MutableStateFlow(
        Descanso(duracionObjetivoSegundos = 90, tiempoRestanteSegundos = 0, estado = EstadoDescanso.DETENIDO)
    )
    private val _explicacionTipoSerie = MutableStateFlow<TipoSerie?>(null)
    private val _isRefreshing = MutableStateFlow(false)
    private val _ejercicioActualIndex = MutableStateFlow(0)
    private val _ejerciciosBloqueados = MutableStateFlow<Set<String>>(emptySet())

    private var timerJob: Job? = null

    val uiState: StateFlow<ActiveWorkoutUiState> = combine(
        sesionRepository.getSesionActiva(),
        ejercicioRepository.getEjercicios()
    ) { sesion, ejercicios ->
        Pair(sesion, ejercicios)
    }.combine(_descanso) { pair, descanso ->
        Triple(pair.first, pair.second, descanso)
    }.combine(_explicacionTipoSerie) { trip, exp ->
        Quadruple(trip.first, trip.second, trip.third, exp)
    }.combine(
        combine(_isRefreshing, _ejercicioActualIndex, _ejerciciosBloqueados) { ref, idx, bloq ->
            Triple(ref, idx, bloq)
        }
    ) { quad, trip2 ->
        val sesion = quad.first
        val ejercicios = quad.second
        val descanso = quad.third
        val explicacion = quad.fourth
        val refreshing = trip2.first
        val currentIndex = trip2.second
        val bloqueados = trip2.third

        val mapEjercicios = ejercicios.associateBy { it.id }
        val tonelaje = sesion?.let { calcularVolumenTotalSesionUseCase(it) } ?: 0.0

        ActiveWorkoutUiState(
            sesionActiva = sesion,
            ejerciciosMap = mapEjercicios,
            tonelajeTotalLbs = tonelaje,
            descanso = descanso,
            explicacionTipoSerie = explicacion,
            ejercicioActualIndex = currentIndex,
            ejerciciosBloqueados = bloqueados,
            isLoading = false,
            isRefreshing = refreshing
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ActiveWorkoutUiState(isLoading = true)
    )

    fun cambiarIndiceEjercicio(nuevoIndex: Int) {
        _ejercicioActualIndex.value = nuevoIndex
    }

    fun bloquearEjercicio(ejercicioId: String) {
        _ejerciciosBloqueados.value = _ejerciciosBloqueados.value + ejercicioId
    }

    fun desbloquearEjercicio(ejercicioId: String) {
        _ejerciciosBloqueados.value = _ejerciciosBloqueados.value - ejercicioId
    }

    fun refrescar() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(800)
            _isRefreshing.value = false
        }
    }

    fun actualizarSerie(
        serieId: String,
        pesoLbs: Double,
        reps: Int,
        rpe: Float?,
        completada: Boolean,
        tipoSerie: TipoSerie
    ) {
        val sesion = uiState.value.sesionActiva ?: return
        val serieExistente = sesion.series.find { it.id == serieId } ?: return

        val serieActualizada = serieExistente.copy(
            pesoUtilizadoLbs = pesoLbs,
            repeticionesRealizadas = reps,
            rpe = rpe,
            completada = completada,
            tipoSerie = tipoSerie
        )

        viewModelScope.launch {
            registrarSerieUseCase(sesion.id, serieActualizada)

            if (completada && !serieExistente.completada) {
                iniciarDescanso(90)
            }
        }
    }

    fun agregarSerie(ejercicioId: String) {
        val sesion = uiState.value.sesionActiva ?: return
        val seriesExistentes = sesion.series.filter { it.ejercicioId == ejercicioId }
        val nuevoNumeroSerie = seriesExistentes.size + 1
        val ultimoPeso = seriesExistentes.lastOrNull()?.pesoUtilizadoLbs ?: 0.0

        val nuevaSerie = SerieRegistro(
            id = UUID.randomUUID().toString(),
            ejercicioId = ejercicioId,
            numeroSerie = nuevoNumeroSerie,
            pesoUtilizadoLbs = ultimoPeso,
            repeticionesRealizadas = 10,
            completada = false,
            tipoSerie = TipoSerie.EFECTIVA
        )

        viewModelScope.launch {
            registrarSerieUseCase(sesion.id, nuevaSerie)
        }
    }

    fun eliminarSerie(serieId: String) {
        val sesion = uiState.value.sesionActiva ?: return
        viewModelScope.launch {
            sesionRepository.eliminarSerie(sesion.id, serieId)
        }
    }

    fun finalizarEntrenamiento(onFinalizado: () -> Unit) {
        val sesion = uiState.value.sesionActiva ?: return
        viewModelScope.launch {
            finalizarSesionUseCase(sesion.id)
            onFinalizado()
        }
    }

    fun cancelarEntrenamiento(onCancelado: () -> Unit) {
        val sesion = uiState.value.sesionActiva ?: return
        viewModelScope.launch {
            cancelarSesionUseCase(sesion.id)
            onCancelado()
        }
    }

    fun mostrarExplicacionTipoSerie(tipoSerie: TipoSerie?) {
        _explicacionTipoSerie.value = tipoSerie
    }

    fun iniciarDescanso(segundosObjetivo: Int) {
        timerJob?.cancel()
        _descanso.value = Descanso(
            duracionObjetivoSegundos = segundosObjetivo,
            tiempoRestanteSegundos = segundosObjetivo,
            estado = EstadoDescanso.CORRIENDO
        )

        timerJob = viewModelScope.launch {
            while (_descanso.value.tiempoRestanteSegundos > 0 && _descanso.value.estado == EstadoDescanso.CORRIENDO) {
                delay(1000)
                val nuevoTiempo = _descanso.value.tiempoRestanteSegundos - 1
                if (nuevoTiempo <= 0) {
                    _descanso.value = _descanso.value.copy(
                        tiempoRestanteSegundos = 0,
                        estado = EstadoDescanso.FINALIZADO
                    )
                } else {
                    _descanso.value = _descanso.value.copy(tiempoRestanteSegundos = nuevoTiempo)
                }
            }
        }
    }

    fun pausarDescanso() {
        timerJob?.cancel()
        _descanso.value = _descanso.value.copy(estado = EstadoDescanso.PAUSADO)
    }

    fun reanudarDescanso() {
        if (_descanso.value.tiempoRestanteSegundos <= 0) return
        _descanso.value = _descanso.value.copy(estado = EstadoDescanso.CORRIENDO)
        timerJob = viewModelScope.launch {
            while (_descanso.value.tiempoRestanteSegundos > 0 && _descanso.value.estado == EstadoDescanso.CORRIENDO) {
                delay(1000)
                val nuevoTiempo = _descanso.value.tiempoRestanteSegundos - 1
                if (nuevoTiempo <= 0) {
                    _descanso.value = _descanso.value.copy(
                        tiempoRestanteSegundos = 0,
                        estado = EstadoDescanso.FINALIZADO
                    )
                } else {
                    _descanso.value = _descanso.value.copy(tiempoRestanteSegundos = nuevoTiempo)
                }
            }
        }
    }

    fun reiniciarDescanso() {
        timerJob?.cancel()
        _descanso.value = Descanso(
            duracionObjetivoSegundos = 90,
            tiempoRestanteSegundos = 0,
            estado = EstadoDescanso.DETENIDO
        )
    }

    fun agregarSegundosDescanso(segundos: Int) {
        val actual = _descanso.value.tiempoRestanteSegundos
        val total = _descanso.value.duracionObjetivoSegundos + segundos
        _descanso.value = _descanso.value.copy(
            duracionObjetivoSegundos = total,
            tiempoRestanteSegundos = actual + segundos
        )
    }
}
