package com.example.fittrack.presentation.planning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.database.dao.CalendarioDao
import com.example.fittrack.data.local.database.entity.CalendarioDiaEntity
import com.example.fittrack.data.local.preferences.ProgresionPreferences
import com.example.fittrack.data.local.preferences.RegistroCicloEjercicio
import com.example.fittrack.domain.model.EstadoPlanificacion
import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.Planificacion
import com.example.fittrack.domain.model.ProgresionCarga
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.model.SemanaPlanificacion
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.TipoProgresion
import com.example.fittrack.domain.repository.PlanificacionRepository
import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import com.example.fittrack.domain.usecase.plan.CalcularObjetivoSemanalEjercicioUseCase
import com.example.fittrack.domain.usecase.plan.EvaluacionFinCiclo
import com.example.fittrack.domain.usecase.plan.ObjetivoSemanalEjercicio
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

data class EjercicioProgresionItem(
    val ejercicioId: String,
    val ejercicioNombre: String,
    val diaNombre: String,
    val numeroCiclo: Int,
    val seriesObjetivo: Int,
    val pesoBaseLbs: Double,
    val pesoEsAutomatico: Boolean,
    val repsBaseSemana1: Int,
    val repsMetaCiclo: Int,
    val incrementoReps: Int,
    val historialCiclos: List<RegistroCicloEjercicio>,
    val objetivo: ObjetivoSemanalEjercicio
)

data class ProgresionDashboardUiState(
    val planActivo: Planificacion? = null,
    val rutinaPlanNombre: String? = null,
    val duracionSemanas: Int = CalcularObjetivoSemanalEjercicioUseCase.DURACION_CICLO_SEMANAS,
    val semanaSeleccionada: Int = 1,
    val incrementoGlobalReps: Int = 2,
    val ejerciciosPlanificados: List<EjercicioProgresionItem> = emptyList(),
    val volumenTotalSemana1Lbs: Double = 0.0,
    val volumenTotalSemanaActualLbs: Double = 0.0,
    val ejerciciosCumplidosCount: Int = 0
)

data class PlanningUiState(
    val diasCalendario: Map<String, CalendarioDiaEntity> = emptyMap(),
    val rutinasDisponibles: List<Rutina> = emptyList(),
    val progresionDashboard: ProgresionDashboardUiState = ProgresionDashboardUiState(),
    val mensajeError: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class PlanningViewModel @Inject constructor(
    private val calendarioDao: CalendarioDao,
    private val rutinaRepository: RutinaRepository,
    private val planificacionRepository: PlanificacionRepository,
    private val sesionRepository: SesionEntrenamientoRepository,
    private val progresionPreferences: ProgresionPreferences,
    private val calcularObjetivoSemanalEjercicioUseCase: CalcularObjetivoSemanalEjercicioUseCase,
    private val iniciarSesionEntrenamientoUseCase: IniciarSesionEntrenamientoUseCase
) : ViewModel() {

    val diasSemanaOrden = listOf("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO")

    private val _mensajeError = MutableStateFlow<String?>(null)

    private val baseDataFlow = combine(
        calendarioDao.getCalendarioSemanal(),
        rutinaRepository.getRutinas(),
        planificacionRepository.getPlanificacionActiva(),
        sesionRepository.getHistorialSesiones()
    ) { calendarioList, rutinas, planActivo, sesiones ->
        BasePlanningData(calendarioList, rutinas, planActivo, sesiones)
    }

    val uiState: StateFlow<PlanningUiState> = combine(
        baseDataFlow,
        progresionPreferences.state,
        _mensajeError
    ) { base, prefsState, error ->
        val mapCalendario = base.calendarioList.associateBy { it.diaSemana }
        val dashboard = buildProgresionDashboard(
            rutinas = base.rutinas,
            planActivo = base.planActivo,
            sesiones = base.sesiones,
            semanaSeleccionada = prefsState.semanaVistaGlobal,
            configsPorEjercicio = prefsState.configsPorEjercicio
        )
        PlanningUiState(
            diasCalendario = mapCalendario,
            rutinasDisponibles = base.rutinas,
            progresionDashboard = dashboard,
            mensajeError = error,
            isLoading = false
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlanningUiState(isLoading = true)
    )

    private fun buildProgresionDashboard(
        rutinas: List<Rutina>,
        planActivo: Planificacion?,
        sesiones: List<com.example.fittrack.domain.model.SesionEntrenamiento>,
        semanaSeleccionada: Int,
        configsPorEjercicio: Map<String, com.example.fittrack.data.local.preferences.EjercicioProgresionConfig>
    ): ProgresionDashboardUiState {
        val rutinaObjetivo = planActivo?.let { plan ->
            rutinas.find { it.id == plan.rutinaBaseId }
        } ?: rutinas.firstOrNull()

        val duracionSemanas = CalcularObjetivoSemanalEjercicioUseCase.DURACION_CICLO_SEMANAS
        val semanaActual = semanaSeleccionada.coerceIn(1, duracionSemanas)
        val incrementoGlobal = planActivo?.semanas
            ?.firstOrNull { it.numeroSemana == semanaActual }
            ?.progresionAplicada?.incrementoReps
            ?: planActivo?.semanas?.firstOrNull()?.progresionAplicada?.incrementoReps
            ?: 2

        if (rutinaObjetivo == null) {
            return ProgresionDashboardUiState(
                planActivo = planActivo,
                duracionSemanas = duracionSemanas,
                semanaSeleccionada = semanaActual,
                incrementoGlobalReps = incrementoGlobal
            )
        }

        val seriesPorEjercicio = mutableMapOf<String, List<SerieRegistro>>()
        sesiones
            .filter { it.estado == EstadoSesion.FINALIZADA }
            .sortedByDescending { it.fechaInicioEpochMs }
            .forEach { sesion ->
                sesion.series
                    .filter { it.completada && it.tipoSerie.cuentaParaVolumenEfectivo }
                    .groupBy { it.ejercicioId }
                    .forEach { (ejId, seriesEj) ->
                        if (!seriesPorEjercicio.containsKey(ejId)) {
                            seriesPorEjercicio[ejId] = seriesEj
                        }
                    }
            }

        val items = rutinaObjetivo.dias.flatMap { dia ->
            dia.ejercicios.map { ejRutina ->
                val ejId = ejRutina.ejercicio.id
                val config = configsPorEjercicio[ejId]
                val ultimasSeries = seriesPorEjercicio[ejId].orEmpty()
                val ultimoPesoHistorial = ultimasSeries.maxOfOrNull { it.pesoUtilizadoLbs }

                val numeroCiclo = config?.numeroCiclo ?: 1
                val pesoBase = config?.pesoBaseLbs ?: ultimoPesoHistorial ?: 0.0
                val pesoEsAutomatico = config?.pesoBaseLbs == null && ultimoPesoHistorial != null
                val repsBase = config?.repsBase ?: ejRutina.repsMinimasObjetivo.coerceAtLeast(1)
                val incrementoEj = config?.incrementoReps ?: incrementoGlobal
                val repsMetaDefault = (repsBase + (duracionSemanas - 1) * incrementoEj)
                    .coerceAtLeast(ejRutina.repsMaximasObjetivo)
                val repsMeta = (config?.repsMeta ?: repsMetaDefault).coerceAtLeast(repsBase)

                val objetivo = calcularObjetivoSemanalEjercicioUseCase(
                    numeroCiclo = numeroCiclo,
                    numeroSemana = semanaActual,
                    repsBaseSemana1 = repsBase,
                    repsMeta = repsMeta,
                    incrementoRepsSemanal = incrementoEj,
                    pesoBaseLbs = pesoBase,
                    seriesObjetivo = ejRutina.seriesObjetivo,
                    ultimasSeriesRealizadas = ultimasSeries
                )

                EjercicioProgresionItem(
                    ejercicioId = ejId,
                    ejercicioNombre = ejRutina.ejercicio.nombre,
                    diaNombre = dia.nombre,
                    numeroCiclo = numeroCiclo,
                    seriesObjetivo = ejRutina.seriesObjetivo,
                    pesoBaseLbs = pesoBase,
                    pesoEsAutomatico = pesoEsAutomatico,
                    repsBaseSemana1 = repsBase,
                    repsMetaCiclo = repsMeta,
                    incrementoReps = incrementoEj,
                    historialCiclos = config?.historialCiclos.orEmpty(),
                    objetivo = objetivo
                )
            }
        }

        return ProgresionDashboardUiState(
            planActivo = planActivo,
            rutinaPlanNombre = rutinaObjetivo.nombre,
            duracionSemanas = duracionSemanas,
            semanaSeleccionada = semanaActual,
            incrementoGlobalReps = incrementoGlobal,
            ejerciciosPlanificados = items,
            volumenTotalSemana1Lbs = items.sumOf { it.objetivo.volumenSemana1Lbs },
            volumenTotalSemanaActualLbs = items.sumOf { it.objetivo.volumenProyectadoLbs },
            ejerciciosCumplidosCount = items.count { it.objetivo.metaSemanaCumplida }
        )
    }

    fun crearOActualizarPlanProgresion(
        rutinaId: String,
        incrementoRepsSemanal: Int
    ) {
        viewModelScope.launch {
            val rutina = uiState.value.rutinasDisponibles.find { it.id == rutinaId } ?: return@launch
            val planAnterior = uiState.value.progresionDashboard.planActivo
            if (planAnterior != null) {
                planificacionRepository.updatePlanificacion(
                    planAnterior.copy(estado = EstadoPlanificacion.ARCHIVADA)
                )
            }

            val planId = UUID.randomUUID().toString()
            val semanasCiclo = CalcularObjetivoSemanalEjercicioUseCase.DURACION_CICLO_SEMANAS
            val incSeguro = incrementoRepsSemanal.coerceIn(1, 5)
            val semanas = (1..semanasCiclo).map { numSemana ->
                SemanaPlanificacion(
                    id = "${planId}_s$numSemana",
                    numeroSemana = numSemana,
                    diasProgramados = rutina.dias,
                    progresionAplicada = ProgresionCarga(
                        id = "${planId}_prog_s$numSemana",
                        tipoProgresion = TipoProgresion.INCREMENTO_REPS,
                        incrementoReps = incSeguro
                    )
                )
            }

            val nuevaPlanificacion = Planificacion(
                id = planId,
                nombre = "Ciclo 5 Semanas - ${rutina.nombre}",
                descripcion = "Sobrecarga progresiva por repeticiones (+$incSeguro reps/sem) antes de evaluar +5 lb",
                rutinaBaseId = rutina.id,
                duracionSemanas = semanasCiclo,
                semanas = semanas,
                estado = EstadoPlanificacion.ACTIVA
            )
            planificacionRepository.insertPlanificacion(nuevaPlanificacion)
            progresionPreferences.setSemanaSeleccionada(1)
        }
    }

    fun seleccionarSemanaProgresion(semana: Int) {
        progresionPreferences.setSemanaSeleccionada(semana)
    }

    fun actualizarConfigEjercicio(
        ejercicioId: String,
        pesoBaseLbs: Double?,
        repsBase: Int?,
        repsMeta: Int?,
        incrementoReps: Int?
    ) {
        progresionPreferences.guardarConfigEjercicio(
            ejercicioId = ejercicioId,
            pesoBaseLbs = pesoBaseLbs,
            repsBase = repsBase,
            repsMeta = repsMeta,
            incrementoReps = incrementoReps
        )
    }

    fun evaluarFinDeCiclo(
        metaRepsAlcanzada: Boolean,
        tecnicaAdecuada: Boolean,
        sesionesCompletadas: Boolean
    ): EvaluacionFinCiclo {
        return calcularObjetivoSemanalEjercicioUseCase.evaluarFinDeCiclo(
            metaRepsAlcanzada = metaRepsAlcanzada,
            tecnicaAdecuada = tecnicaAdecuada,
            sesionesCompletadas = sesionesCompletadas
        )
    }

    fun completarCicloEjercicio(
        item: EjercicioProgresionItem,
        subir5Lb: Boolean,
        nuevaBaseReps: Int,
        nuevaMetaReps: Int
    ) {
        val nuevoPeso = if (subir5Lb) {
            item.pesoBaseLbs + CalcularObjetivoSemanalEjercicioUseCase.INCREMENTO_PESO_CICLO_LBS
        } else {
            item.pesoBaseLbs
        }
        val baseSegura = nuevaBaseReps.coerceAtLeast(1)
        val metaSegura = nuevaMetaReps.coerceAtLeast(baseSegura)

        val registro = RegistroCicloEjercicio(
            numeroCiclo = item.numeroCiclo,
            pesoLbs = item.pesoBaseLbs,
            repsIniciales = item.repsBaseSemana1,
            repsMeta = item.repsMetaCiclo,
            repsLogradas = item.objetivo.ultimasRepsRegistradas ?: item.objetivo.repsObjetivo,
            subioPeso = subir5Lb,
            fechaFinEpochMs = System.currentTimeMillis()
        )

        progresionPreferences.iniciarNuevoCicloEjercicio(
            ejercicioId = item.ejercicioId,
            registroCicloAnterior = registro,
            nuevoPesoBaseLbs = nuevoPeso,
            nuevaBaseReps = baseSegura,
            nuevaMetaReps = metaSegura,
            incrementoReps = item.incrementoReps
        )
        progresionPreferences.setSemanaSeleccionada(1)
    }

    fun asignarRutinaADia(diaSemana: String, rutinaId: String, diaRutinaId: String, rutinaNombre: String, diaNombre: String) {
        viewModelScope.launch {
            val entity = CalendarioDiaEntity(
                diaSemana = diaSemana,
                rutinaId = rutinaId,
                diaRutinaId = diaRutinaId,
                rutinaNombre = rutinaNombre,
                diaNombre = diaNombre
            )
            calendarioDao.asignarDia(entity)
        }
    }

    fun limpiarDia(diaSemana: String) {
        viewModelScope.launch {
            calendarioDao.limpiarDia(diaSemana)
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

    private data class BasePlanningData(
        val calendarioList: List<CalendarioDiaEntity>,
        val rutinas: List<Rutina>,
        val planActivo: Planificacion?,
        val sesiones: List<com.example.fittrack.domain.model.SesionEntrenamiento>
    )
}
