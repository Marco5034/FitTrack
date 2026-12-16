package com.example.fittrack.presentation.coach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.database.FitTrackDatabase
import com.example.fittrack.data.local.preferences.CoachPreferences
import com.example.fittrack.data.local.preferences.ProgresionPreferences
import com.example.fittrack.data.remote.CoachChatMessage
import com.example.fittrack.data.remote.GeminiCoachReply
import com.example.fittrack.data.remote.GeminiCoachService
import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.EjercicioRutina
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.GrupoMuscular
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.repository.EjercicioRepository
import com.example.fittrack.domain.repository.PlanificacionRepository
import com.example.fittrack.domain.repository.RegistroPesoCorporalRepository
import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import com.example.fittrack.domain.usecase.plan.BuildCoachContextUseCase
import com.example.fittrack.domain.usecase.plan.CoachContextSummary
import com.example.fittrack.domain.usecase.routine.CrearRutinaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

data class CoachUiState(
    val mensajes: List<CoachChatMessage> = emptyList(),
    val tieneApiKey: Boolean = false,
    val apiKeyActual: String = "",
    val totalSesionesContexto: Int = 0,
    val totalEjerciciosContexto: Int = 0,
    val estaRespondiendo: Boolean = false,
    val mensajeError: String? = null
)

@HiltViewModel
class CoachViewModel @Inject constructor(
    rutinaRepository: RutinaRepository,
    planificacionRepository: PlanificacionRepository,
    sesionRepository: SesionEntrenamientoRepository,
    pesoRepository: RegistroPesoCorporalRepository,
    private val ejercicioRepository: EjercicioRepository,
    private val fitTrackDatabase: FitTrackDatabase,
    private val progresionPreferences: ProgresionPreferences,
    private val coachPreferences: CoachPreferences,
    private val buildCoachContextUseCase: BuildCoachContextUseCase,
    private val crearRutinaUseCase: CrearRutinaUseCase,
    private val geminiCoachService: GeminiCoachService
) : ViewModel() {

    private val mensajeBienvenida = CoachChatMessage(
        id = "welcome",
        esUsuario = false,
        texto = "¡Hola! Soy tu Entrenador Virtual en FitTrack. Puedo revisar tu progreso, resolver dudas y también crear y guardar rutinas directamente en tu app."
    )

    private val _mensajes = MutableStateFlow(listOf(mensajeBienvenida))
    private val _estaRespondiendo = MutableStateFlow(false)
    private val _mensajeError = MutableStateFlow<String?>(null)
    private var ultimoContexto: CoachContextSummary? = null
    private var catalogoEjerciciosActual: List<Ejercicio> = emptyList()

    private val datosUsuarioFlow = combine(
        rutinaRepository.getRutinas(),
        planificacionRepository.getPlanificacionActiva(),
        sesionRepository.getHistorialSesiones(),
        pesoRepository.getHistorialPeso(),
        ejercicioRepository.getEjercicios()
    ) { rutinas, planActivo, sesiones, pesos, ejercicios ->
        catalogoEjerciciosActual = ejercicios
        DatosCoachBase(rutinas, planActivo, sesiones, pesos, ejercicios)
    }

    private val contextoFlow = combine(
        datosUsuarioFlow,
        progresionPreferences.state
    ) { datos, prefs ->
        buildCoachContextUseCase(
            rutinas = datos.rutinas,
            planActivo = datos.planActivo,
            sesiones = datos.sesiones,
            pesosCorporales = datos.pesos,
            ejerciciosCatalogo = datos.ejercicios,
            semanaActualVista = prefs.semanaVistaGlobal,
            configsPorEjercicio = prefs.configsPorEjercicio
        ).also { ultimoContexto = it }
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<CoachUiState> = combine(
        contextoFlow,
        coachPreferences.apiKey,
        _mensajes,
        _estaRespondiendo,
        _mensajeError
    ) { contexto, apiKey, mensajes, respondiendo, error ->
        CoachUiState(
            mensajes = mensajes,
            tieneApiKey = apiKey.isNotBlank(),
            apiKeyActual = apiKey,
            totalSesionesContexto = contexto.totalSesionesFinalizadas,
            totalEjerciciosContexto = contexto.totalEjerciciosEnRutina,
            estaRespondiendo = respondiendo,
            mensajeError = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CoachUiState()
    )

    fun guardarApiKey(key: String) {
        coachPreferences.guardarApiKey(key)
        _mensajeError.value = null
    }

    fun enviarMensaje(texto: String) {
        val limpio = texto.trim()
        if (limpio.isBlank() || _estaRespondiendo.value) return

        val key = coachPreferences.apiKey.value
        if (key.isBlank()) {
            _mensajeError.value = "Configura primero tu API key gratuita de Google AI Studio (ícono de llave arriba)."
            return
        }

        val historialPrevio = _mensajes.value
        val msgUsuario = CoachChatMessage(
            id = UUID.randomUUID().toString(),
            esUsuario = true,
            texto = limpio
        )
        _mensajes.value = historialPrevio + msgUsuario
        _estaRespondiendo.value = true
        _mensajeError.value = null

        viewModelScope.launch {
            val systemContext = ultimoContexto?.promptContext
                ?: "Eres el Entrenador Virtual de FitTrack. Responde en español."

            val resultado = geminiCoachService.enviarMensaje(
                apiKey = key,
                systemContext = systemContext,
                historial = historialPrevio.filter { it.id != "welcome" },
                nuevoMensajeUsuario = limpio
            )

            resultado.onSuccess { reply ->
                when (reply) {
                    is GeminiCoachReply.TextReply -> {
                        _mensajes.value = _mensajes.value + CoachChatMessage(
                            id = UUID.randomUUID().toString(),
                            esUsuario = false,
                            texto = reply.texto
                        )
                    }
                    is GeminiCoachReply.CreateRoutineCall -> {
                        val confirmacion = guardarRutinaDesdeIA(reply)
                        _mensajes.value = _mensajes.value + CoachChatMessage(
                            id = UUID.randomUUID().toString(),
                            esUsuario = false,
                            texto = confirmacion
                        )
                    }
                }
            }.onFailure { err ->
                _mensajeError.value = err.message ?: "No se pudo conectar con Gemini."
            }
            _estaRespondiendo.value = false
        }
    }

    private suspend fun guardarRutinaDesdeIA(call: GeminiCoachReply.CreateRoutineCall): String {
        return try {
            val rutinaId = UUID.randomUUID().toString()
            val mapPorId = catalogoEjerciciosActual.associateBy { it.id }.toMutableMap()
            val mapPorNombre = catalogoEjerciciosActual.associateBy { it.nombre.lowercase() }.toMutableMap()
            val nuevosEjerciciosCreados = mutableListOf<String>()

            val dias = call.dias.mapIndexed { diaIdx, diaDraft ->
                val diaId = "${rutinaId}_d${diaIdx + 1}"
                val ejerciciosDia = diaDraft.ejercicios.mapIndexedNotNull { ejIdx, ejDraft ->
                    val nombreBuscado = ejDraft.nombreEjercicio.ifBlank { ejDraft.ejercicioId }.trim()
                    if (nombreBuscado.isBlank()) return@mapIndexedNotNull null

                    val existente = mapPorId[ejDraft.ejercicioId]
                        ?: mapPorNombre[nombreBuscado.lowercase()]
                        ?: mapPorNombre.values.firstOrNull {
                            it.nombre.contains(nombreBuscado, ignoreCase = true)
                        }

                    val ejercicio = existente ?: run {
                        val grupo = runCatching {
                            GrupoMuscular.valueOf(ejDraft.grupoMuscular.uppercase())
                        }.getOrDefault(GrupoMuscular.OTRO)
                        val equipo = runCatching {
                            Equipamiento.valueOf(ejDraft.equipamiento.uppercase())
                        }.getOrDefault(Equipamiento.OTRO)

                        val nuevo = Ejercicio(
                            id = "ej_custom_${UUID.randomUUID().toString().take(8)}",
                            nombre = nombreBuscado,
                            grupoMuscularPrincipal = grupo,
                            equipamiento = equipo,
                            descripcion = "Ejercicio personalizado agregado por el Entrenador IA.",
                            esPersonalizado = true
                        )
                        ejercicioRepository.insertEjercicio(nuevo)
                        mapPorId[nuevo.id] = nuevo
                        mapPorNombre[nuevo.nombre.lowercase()] = nuevo
                        nuevosEjerciciosCreados.add(nuevo.nombre)
                        nuevo
                    }

                    EjercicioRutina(
                        id = "${diaId}_e${ejIdx + 1}",
                        ejercicio = ejercicio,
                        orden = ejIdx + 1,
                        seriesObjetivo = ejDraft.series,
                        repsMinimasObjetivo = ejDraft.repsMin,
                        repsMaximasObjetivo = ejDraft.repsMax,
                        descansoObjetivoSegundos = ejDraft.descansoSegundos
                    )
                }

                DiaRutina(
                    id = diaId,
                    nombre = diaDraft.nombre,
                    orden = diaIdx + 1,
                    ejercicios = ejerciciosDia
                )
            }

            if (dias.isEmpty() || dias.all { it.ejercicios.isEmpty() }) {
                return "No pude guardar la rutina porque no se incluyeron ejercicios válidos. Intenta pedirla de nuevo."
            }

            val nuevaRutina = Rutina(
                id = rutinaId,
                nombre = call.nombre,
                descripcion = call.descripcion,
                dias = dias
            )
            crearRutinaUseCase(nuevaRutina)

            val resumenDias = dias.joinToString("\n") { dia ->
                "• ${dia.nombre} (${dia.ejercicios.size} ejercicios)"
            }
            val extraNuevos = if (nuevosEjerciciosCreados.isNotEmpty()) {
                "\n\n➕ Ejercicios agregados a tu catálogo: ${nuevosEjerciciosCreados.joinToString(", ")}"
            } else {
                ""
            }
            val prefijo = call.textoOpcional?.let { "$it\n\n" }.orEmpty()
            "${prefijo}✅ Rutina \"${nuevaRutina.nombre}\" creada y guardada en tu pestaña Rutinas:\n$resumenDias$extraNuevos"
        } catch (e: Exception) {
            "No pude guardar la rutina: ${e.message ?: "error desconocido"}"
        }
    }

    fun limpiarTodosLosDatos() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                fitTrackDatabase.clearAllTables()
                fitTrackDatabase.ejercicioDao().insertEjercicios(FitTrackDatabase.getInitialExercises())
            }
            progresionPreferences.limpiarTodo()
            _mensajeError.value = null
            _mensajes.value = listOf(
                mensajeBienvenida,
                CoachChatMessage(
                    id = UUID.randomUUID().toString(),
                    esUsuario = false,
                    texto = "🧹 Listo, la app quedó en 0 (sin rutinas, sesiones ni historial). Pídeme que cree tu nueva rutina cuando quieras."
                )
            )
        }
    }

    fun limpiarError() {
        _mensajeError.value = null
    }

    private data class DatosCoachBase(
        val rutinas: List<Rutina>,
        val planActivo: com.example.fittrack.domain.model.Planificacion?,
        val sesiones: List<com.example.fittrack.domain.model.SesionEntrenamiento>,
        val pesos: List<com.example.fittrack.domain.model.RegistroPesoCorporal>,
        val ejercicios: List<Ejercicio>
    )
}
