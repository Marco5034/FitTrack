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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class DiaCalendarioEnVivo(
    val diaSemana: String,
    val fechaTexto: String,
    val esHoy: Boolean,
    val entrenadoEstaSemana: Boolean,
    val asignacion: CalendarioDiaEntity?
)

enum class EstadoDiaCalendario {
    ENTRENADO,
    NO_ENTRENADO,
    FUTURO_PLANIFICADO,
    DESCANSO
}

data class DiaMesUi(
    val numeroDia: Int,
    val diaSemana: String,
    val esHoy: Boolean,
    val estado: EstadoDiaCalendario,
    val asignacion: CalendarioDiaEntity?
)

data class CalendarioMensualUiState(
    val tituloMes: String = "",
    val fechaHoyCompleta: String = "",
    val diaHoy: DiaCalendarioEnVivo? = null,
    val celdasMes: List<DiaMesUi?> = emptyList(),
    val offsetMes: Int = 0
)

data class EjercicioProgresionItem(
    val ejercicioId: String,
    val ejercicioNombre: String,
    val diaRutinaId: String,
    val diaNombre: String,
    val numeroCiclo: Int,
    val seriesObjetivo: Int,
    val pesoBaseLbs: Double,
    val pesoEsAutomatico: Boolean,
    val repsBaseSemana1: Int,
    val repsMetaCiclo: Int,
    val incrementoReps: Int,
    val historialCiclos: List<RegistroCicloEjercicio>,
    val objetivo: ObjetivoSemanalEjercicio,
    val objetivoSiguienteSemana: ObjetivoSemanalEjercicio?
)

data class ProgresionDashboardUiState(
    val planActivo: Planificacion? = null,
    val rutinaPlanNombre: String? = null,
    val duracionSemanas: Int = CalcularObjetivoSemanalEjercicioUseCase.DURACION_CICLO_SEMANAS,
    val semanaSeleccionada: Int = 1,
    val incrementoGlobalReps: Int = 2,
    val diasFiltro: List<String> = emptyList(),
    val ejerciciosPlanificados: List<EjercicioProgresionItem> = emptyList(),
    val volumenTotalSemana1Lbs: Double = 0.0,
    val volumenTotalSemanaActualLbs: Double = 0.0,
    val ejerciciosCumplidosCount: Int = 0
)

data class PlanningUiState(
    val diasCalendario: Map<String, CalendarioDiaEntity> = emptyMap(),
    val calendarioEnVivo: List<DiaCalendarioEnVivo> = emptyList(),
    val calendarioMensual: CalendarioMensualUiState = CalendarioMensualUiState(),
    val entrenadosEstaSemanaCount: Int = 0,
    val diasAsignadosCount: Int = 0,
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
    private val _offsetMes = MutableStateFlow(0)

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
        _offsetMes,
        _mensajeError
    ) { base, prefsState, offsetMes, error ->
        val mapCalendario = base.calendarioList.associateBy { it.diaSemana }
        val calendarioEnVivo = buildCalendarioEnVivo(mapCalendario, base.sesiones)
        val calendarioMensual = buildCalendarioMensual(
            mapCalendario = mapCalendario,
            sesiones = base.sesiones,
            calendarioEnVivo = calendarioEnVivo,
            offsetMes = offsetMes
        )
        val dashboard = buildProgresionDashboard(
            rutinas = base.rutinas,
            planActivo = base.planActivo,
            sesiones = base.sesiones,
            semanaSeleccionada = prefsState.semanaVistaGlobal,
            configsPorEjercicio = prefsState.configsPorEjercicio
        )
        PlanningUiState(
            diasCalendario = mapCalendario,
            calendarioEnVivo = calendarioEnVivo,
            calendarioMensual = calendarioMensual,
            entrenadosEstaSemanaCount = calendarioEnVivo.count { it.entrenadoEstaSemana },
            diasAsignadosCount = calendarioEnVivo.count { it.asignacion?.rutinaNombre != null },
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

                val objetivoSiguienteSemana = if (semanaActual < duracionSemanas) {
                    calcularObjetivoSemanalEjercicioUseCase(
                        numeroCiclo = numeroCiclo,
                        numeroSemana = semanaActual + 1,
                        repsBaseSemana1 = repsBase,
                        repsMeta = repsMeta,
                        incrementoRepsSemanal = incrementoEj,
                        pesoBaseLbs = pesoBase,
                        seriesObjetivo = ejRutina.seriesObjetivo,
                        ultimasSeriesRealizadas = ultimasSeries
                    )
                } else {
                    null
                }

                EjercicioProgresionItem(
                    ejercicioId = ejId,
                    ejercicioNombre = ejRutina.ejercicio.nombre,
                    diaRutinaId = dia.id,
                    diaNombre = dia.nombre,
                    numeroCiclo = numeroCiclo,
                    seriesObjetivo = ejRutina.seriesObjetivo,
                    pesoBaseLbs = pesoBase,
                    pesoEsAutomatico = pesoEsAutomatico,
                    repsBaseSemana1 = repsBase,
                    repsMetaCiclo = repsMeta,
                    incrementoReps = incrementoEj,
                    historialCiclos = config?.historialCiclos.orEmpty(),
                    objetivo = objetivo,
                    objetivoSiguienteSemana = objetivoSiguienteSemana
                )
            }
        }

        val diasFiltro = items.map { it.diaNombre }.distinct()

        return ProgresionDashboardUiState(
            planActivo = planActivo,
            rutinaPlanNombre = rutinaObjetivo.nombre,
            duracionSemanas = duracionSemanas,
            semanaSeleccionada = semanaActual,
            incrementoGlobalReps = incrementoGlobal,
            diasFiltro = diasFiltro,
            ejerciciosPlanificados = items,
            volumenTotalSemana1Lbs = items.sumOf { it.objetivo.volumenSemana1Lbs },
            volumenTotalSemanaActualLbs = items.sumOf { it.objetivo.volumenProyectadoLbs },
            ejerciciosCumplidosCount = items.count { it.objetivo.metaSemanaCumplida }
        )
    }

    private fun buildCalendarioEnVivo(
        mapCalendario: Map<String, CalendarioDiaEntity>,
        sesiones: List<com.example.fittrack.domain.model.SesionEntrenamiento>
    ): List<DiaCalendarioEnVivo> {
        val hoyCal = Calendar.getInstance()
        val hoyDiaOfYear = hoyCal.get(Calendar.DAY_OF_YEAR)
        val hoyYear = hoyCal.get(Calendar.YEAR)

        val lunesCal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val inicioSemanaMs = lunesCal.timeInMillis
        val sesionesEstaSemana = sesiones.filter {
            it.estado == EstadoSesion.FINALIZADA && it.fechaInicioEpochMs >= inicioSemanaMs
        }
        val dateFormat = SimpleDateFormat("dd MMM", Locale("es", "ES"))

        return diasSemanaOrden.mapIndexed { index, diaSemana ->
            val diaCal = (lunesCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, index)
            }
            val inicioDiaMs = diaCal.timeInMillis
            val finDiaMs = inicioDiaMs + 24L * 60 * 60 * 1000
            val esHoy = diaCal.get(Calendar.YEAR) == hoyYear &&
                diaCal.get(Calendar.DAY_OF_YEAR) == hoyDiaOfYear
            val asignacion = mapCalendario[diaSemana]

            val entrenadoEnFecha = sesionesEstaSemana.any {
                it.fechaInicioEpochMs in inicioDiaMs until finDiaMs
            }
            val entrenadoPorDiaRutina = asignacion?.diaRutinaId != null &&
                sesionesEstaSemana.any { it.diaRutinaOrigenId == asignacion.diaRutinaId }

            DiaCalendarioEnVivo(
                diaSemana = diaSemana,
                fechaTexto = dateFormat.format(Date(inicioDiaMs)),
                esHoy = esHoy,
                entrenadoEstaSemana = entrenadoEnFecha || entrenadoPorDiaRutina,
                asignacion = asignacion
            )
        }
    }

    private fun buildCalendarioMensual(
        mapCalendario: Map<String, CalendarioDiaEntity>,
        sesiones: List<com.example.fittrack.domain.model.SesionEntrenamiento>,
        calendarioEnVivo: List<DiaCalendarioEnVivo>,
        offsetMes: Int
    ): CalendarioMensualUiState {
        val localeEs = Locale.Builder().setLanguage("es").setRegion("ES").build()
        val hoyCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val hoyInicioMs = hoyCal.timeInMillis
        val hoyYear = hoyCal.get(Calendar.YEAR)
        val hoyDayOfYear = hoyCal.get(Calendar.DAY_OF_YEAR)

        val mesCal = (hoyCal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offsetMes)
        }

        val tituloMes = SimpleDateFormat("MMMM yyyy", localeEs)
            .format(mesCal.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeEs) else it.toString() }
        val fechaHoyCompleta = SimpleDateFormat("EEEE, d 'de' MMMM", localeEs)
            .format(hoyCal.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeEs) else it.toString() }

        val diasEnMes = mesCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val primerDiaSemana = mesCal.get(Calendar.DAY_OF_WEEK) // Sunday=1, Monday=2...
        val espaciosIniciales = when (primerDiaSemana) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }

        val diasConSesionFinalizada = sesiones
            .filter { it.estado == EstadoSesion.FINALIZADA }
            .map { sesion ->
                val c = Calendar.getInstance().apply { timeInMillis = sesion.fechaInicioEpochMs }
                "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
            }
            .toSet()

        val celdas = mutableListOf<DiaMesUi?>()
        repeat(espaciosIniciales) { celdas.add(null) }

        for (diaNum in 1..diasEnMes) {
            val diaCal = (mesCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, diaNum)
            }
            val dayOfWeekIndex = when (diaCal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                else -> 6
            }
            val diaSemanaStr = diasSemanaOrden[dayOfWeekIndex]
            val asignacion = mapCalendario[diaSemanaStr]
            val tieneRutina = asignacion?.rutinaNombre != null
            val claveFecha = "${diaCal.get(Calendar.YEAR)}-${diaCal.get(Calendar.DAY_OF_YEAR)}"
            val seEntreno = claveFecha in diasConSesionFinalizada
            val esHoy = diaCal.get(Calendar.YEAR) == hoyYear &&
                diaCal.get(Calendar.DAY_OF_YEAR) == hoyDayOfYear
            val esFuturo = diaCal.timeInMillis > hoyInicioMs

            val estado = when {
                !tieneRutina -> EstadoDiaCalendario.DESCANSO
                seEntreno -> EstadoDiaCalendario.ENTRENADO
                esFuturo -> EstadoDiaCalendario.FUTURO_PLANIFICADO
                else -> EstadoDiaCalendario.NO_ENTRENADO
            }

            celdas.add(
                DiaMesUi(
                    numeroDia = diaNum,
                    diaSemana = diaSemanaStr,
                    esHoy = esHoy,
                    estado = estado,
                    asignacion = asignacion
                )
            )
        }

        return CalendarioMensualUiState(
            tituloMes = tituloMes,
            fechaHoyCompleta = fechaHoyCompleta,
            diaHoy = calendarioEnVivo.firstOrNull { it.esHoy },
            celdasMes = celdas,
            offsetMes = offsetMes
        )
    }

    fun cambiarMesCalendario(delta: Int) {
        _offsetMes.value += delta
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

    fun rotarIntercambiarDias(diaOrigen: String, diaDestino: String) {
        if (diaOrigen == diaDestino) return
        viewModelScope.launch {
            calendarioDao.intercambiarDias(diaOrigen, diaDestino)
        }
    }

    fun rotarDiaAFecha(diaOrigen: String, diaDestino: String) {
        rotarIntercambiarDias(diaOrigen, diaDestino)
    }

    fun cambiarDiaPorOtroDeRutina(
        diaSemana: String,
        rutinaId: String,
        nuevoDiaRutinaId: String,
        rutinaNombre: String,
        nuevoDiaNombre: String
    ) {
        asignarRutinaADia(diaSemana, rutinaId, nuevoDiaRutinaId, rutinaNombre, nuevoDiaNombre)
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
