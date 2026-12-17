package com.example.fittrack.presentation.coach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.database.FitTrackDatabase
import com.example.fittrack.data.local.database.dao.CalendarioDao
import com.example.fittrack.data.local.database.dao.CoachMensajeDao
import com.example.fittrack.data.local.database.entity.CoachConversacionEntity
import com.example.fittrack.data.local.database.entity.CoachMensajeEntity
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

data class CoachUiState(
    val conversaciones: List<CoachConversacionEntity> = emptyList(),
    val conversacionActivaId: String? = null,
    val tituloConversacionActiva: String = "Entrenador Virtual IA",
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
    private val rutinaRepository: RutinaRepository,
    planificacionRepository: PlanificacionRepository,
    sesionRepository: SesionEntrenamientoRepository,
    pesoRepository: RegistroPesoCorporalRepository,
    private val ejercicioRepository: EjercicioRepository,
    private val calendarioDao: CalendarioDao,
    private val coachMensajeDao: CoachMensajeDao,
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

    private val _conversacionActivaId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val mensajesFlow = _conversacionActivaId.flatMapLatest { convId ->
        if (convId == null) {
            flowOf(emptyList())
        } else {
            coachMensajeDao.getMensajesPorConversacion(convId).map { entities ->
                val historial = entities.map { entity ->
                    CoachChatMessage(
                        id = entity.id,
                        esUsuario = entity.esUsuario,
                        texto = entity.texto
                    )
                }
                listOf(mensajeBienvenida) + historial
            }
        }
    }

    private val _estaRespondiendo = MutableStateFlow(false)
    private val _mensajeError = MutableStateFlow<String?>(null)
    private var ultimoContexto: CoachContextSummary? = null
    private var catalogoEjerciciosActual: List<Ejercicio> = emptyList()
    private var rutinasActuales: List<Rutina> = emptyList()
    private var mensajesActuales: List<CoachChatMessage> = emptyList()
    private var conversacionesActuales: List<CoachConversacionEntity> = emptyList()

    private val datosUsuarioFlow = combine(
        rutinaRepository.getRutinas(),
        planificacionRepository.getPlanificacionActiva(),
        sesionRepository.getHistorialSesiones(),
        pesoRepository.getHistorialPeso(),
        ejercicioRepository.getEjercicios()
    ) { rutinas, planActivo, sesiones, pesos, ejercicios ->
        rutinasActuales = rutinas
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

    private val chatDataFlow = combine(
        coachMensajeDao.getConversaciones(),
        _conversacionActivaId,
        mensajesFlow
    ) { conversaciones, activeId, mensajes ->
        conversacionesActuales = conversaciones
        mensajesActuales = mensajes
        Triple(conversaciones, activeId, mensajes)
    }

    val uiState: StateFlow<CoachUiState> = combine(
        contextoFlow,
        coachPreferences.apiKey,
        chatDataFlow,
        _estaRespondiendo,
        _mensajeError
    ) { contexto, apiKey, chatData, respondiendo, error ->
        val (conversaciones, activeId, mensajes) = chatData
        val tituloActivo = conversaciones.firstOrNull { it.id == activeId }?.titulo ?: "Nueva conversación"
        CoachUiState(
            conversaciones = conversaciones,
            conversacionActivaId = activeId,
            tituloConversacionActiva = tituloActivo,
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

    fun crearNuevaConversacion() {
        val nuevaId = UUID.randomUUID().toString()
        val ahora = System.currentTimeMillis()
        viewModelScope.launch {
            coachMensajeDao.insertConversacion(
                CoachConversacionEntity(
                    id = nuevaId,
                    titulo = "Nueva conversación",
                    ultimoMensaje = "Inicia tu consulta con el entrenador",
                    fechaActualizacionEpochMs = ahora
                )
            )
            _conversacionActivaId.value = nuevaId
            _mensajeError.value = null
        }
    }

    fun abrirConversacion(conversacionId: String) {
        _conversacionActivaId.value = conversacionId
        _mensajeError.value = null
    }

    fun volverAListaConversaciones() {
        _conversacionActivaId.value = null
        _mensajeError.value = null
    }

    fun eliminarConversacion(conversacionId: String) {
        viewModelScope.launch {
            coachMensajeDao.deleteConversacionCompleta(conversacionId)
            if (_conversacionActivaId.value == conversacionId) {
                _conversacionActivaId.value = null
            }
        }
    }

    fun enviarMensaje(texto: String) {
        val limpio = texto.trim()
        if (limpio.isBlank() || _estaRespondiendo.value) return

        val key = coachPreferences.apiKey.value
        if (key.isBlank()) {
            _mensajeError.value = "Configura primero tu API key gratuita de Google AI Studio (ícono de llave arriba)."
            return
        }

        val convId = _conversacionActivaId.value ?: UUID.randomUUID().toString().also {
            _conversacionActivaId.value = it
        }
        val historialPrevio = mensajesActuales
        _estaRespondiendo.value = true
        _mensajeError.value = null

        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val convActual = conversacionesActuales.firstOrNull { it.id == convId }
            val tituloNuevo = if (convActual == null || convActual.titulo == "Nueva conversación") {
                if (limpio.length > 42) "${limpio.take(42)}..." else limpio
            } else {
                convActual.titulo
            }
            coachMensajeDao.insertConversacion(
                CoachConversacionEntity(
                    id = convId,
                    titulo = tituloNuevo,
                    ultimoMensaje = limpio,
                    fechaActualizacionEpochMs = ahora
                )
            )
            coachMensajeDao.insertMensaje(
                CoachMensajeEntity(
                    id = UUID.randomUUID().toString(),
                    conversacionId = convId,
                    esUsuario = true,
                    texto = limpio,
                    fechaEpochMs = ahora
                )
            )

            val systemContext = ultimoContexto?.promptContext
                ?: "Eres el Entrenador Virtual de FitTrack. Responde en español."

            val resultado = geminiCoachService.enviarMensaje(
                apiKey = key,
                systemContext = systemContext,
                historial = historialPrevio.filter { it.id != "welcome" },
                nuevoMensajeUsuario = limpio
            )

            resultado.onSuccess { reply ->
                val textoRespuesta = when (reply) {
                    is GeminiCoachReply.TextReply -> reply.texto
                    is GeminiCoachReply.CreateRoutineCall -> guardarRutinaDesdeIA(reply)
                    is GeminiCoachReply.AddExercisesToRoutineCall -> agregarEjerciciosARutinaDesdeIA(reply)
                    is GeminiCoachReply.RotateRoutineCall -> rotarRutinaDesdeIA(reply)
                }
                val finMs = System.currentTimeMillis()
                coachMensajeDao.insertMensaje(
                    CoachMensajeEntity(
                        id = UUID.randomUUID().toString(),
                        conversacionId = convId,
                        esUsuario = false,
                        texto = textoRespuesta,
                        fechaEpochMs = finMs
                    )
                )
                coachMensajeDao.insertConversacion(
                    CoachConversacionEntity(
                        id = convId,
                        titulo = tituloNuevo,
                        ultimoMensaje = textoRespuesta,
                        fechaActualizacionEpochMs = finMs
                    )
                )
            }.onFailure { err ->
                _mensajeError.value = err.message ?: "No se pudo conectar con Gemini."
            }
            _estaRespondiendo.value = false
        }
    }

    private suspend fun rotarRutinaDesdeIA(call: GeminiCoachReply.RotateRoutineCall): String {
        val diasValidos = setOf("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO")
        if (call.diaOrigen !in diasValidos || call.diaDestino !in diasValidos) {
            return "No pude rotar la rutina porque los días indicados (${call.diaOrigen} / ${call.diaDestino}) no son válidos."
        }
        if (call.diaOrigen == call.diaDestino) {
            return "Los días origen y destino son iguales (${call.diaOrigen})."
        }
        calendarioDao.intercambiarDias(call.diaOrigen, call.diaDestino)
        val prefijo = call.textoOpcional?.let { "$it\n\n" }.orEmpty()
        return "${prefijo}🔄 Listo: roté el entrenamiento de **${call.diaOrigen}** con **${call.diaDestino}** en tu Calendario."
    }

    fun nuevaConversacion() {
        crearNuevaConversacion()
    }

    private suspend fun resolverOCrearEjercicio(
        ejDraft: com.example.fittrack.data.remote.CrearEjercicioDraft,
        mapPorId: MutableMap<String, Ejercicio>,
        mapPorNombre: MutableMap<String, Ejercicio>,
        nuevosEjerciciosCreados: MutableList<String>
    ): Ejercicio? {
        val nombreBuscado = ejDraft.nombreEjercicio.ifBlank { ejDraft.ejercicioId }.trim()
        if (nombreBuscado.isBlank()) return null

        val existente = mapPorId[ejDraft.ejercicioId]
            ?: mapPorNombre[nombreBuscado.lowercase()]
            ?: mapPorNombre.values.firstOrNull {
                it.nombre.contains(nombreBuscado, ignoreCase = true)
            }

        return existente ?: run {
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
    }

    private suspend fun agregarEjerciciosARutinaDesdeIA(
        call: GeminiCoachReply.AddExercisesToRoutineCall
    ): String {
        return try {
            val rutinaObjetivo = rutinasActuales.firstOrNull {
                call.rutinaId.isNotBlank() && it.id == call.rutinaId
            } ?: rutinasActuales.firstOrNull {
                call.nombreRutina.isNotBlank() && it.nombre.contains(call.nombreRutina, ignoreCase = true)
            } ?: rutinasActuales.firstOrNull()

            if (rutinaObjetivo == null) {
                return "No encontré ninguna rutina existente para agregar esos ejercicios. Si quieres, pídeme que cree una rutina nueva."
            }

            val diaObjetivo = rutinaObjetivo.dias.firstOrNull {
                call.diaNombre.isNotBlank() && it.nombre.contains(call.diaNombre, ignoreCase = true)
            } ?: rutinaObjetivo.dias.firstOrNull()

            if (diaObjetivo == null) {
                return "La rutina \"${rutinaObjetivo.nombre}\" no tiene días configurados."
            }

            val mapPorId = catalogoEjerciciosActual.associateBy { it.id }.toMutableMap()
            val mapPorNombre = catalogoEjerciciosActual.associateBy { it.nombre.lowercase() }.toMutableMap()
            val nuevosEjerciciosCreados = mutableListOf<String>()

            val ordenInicial = diaObjetivo.ejercicios.size
            val ejerciciosAgregados = call.ejercicios.mapIndexedNotNull { idx, ejDraft ->
                val ejercicio = resolverOCrearEjercicio(ejDraft, mapPorId, mapPorNombre, nuevosEjerciciosCreados)
                    ?: return@mapIndexedNotNull null

                EjercicioRutina(
                    id = "${diaObjetivo.id}_e_${UUID.randomUUID().toString().take(6)}",
                    ejercicio = ejercicio,
                    orden = ordenInicial + idx + 1,
                    seriesObjetivo = ejDraft.series,
                    repsMinimasObjetivo = ejDraft.repsMin,
                    repsMaximasObjetivo = ejDraft.repsMax,
                    descansoObjetivoSegundos = ejDraft.descansoSegundos
                )
            }

            if (ejerciciosAgregados.isEmpty()) {
                return "No se especificaron ejercicios válidos para agregar."
            }

            val diasActualizados = rutinaObjetivo.dias.map { dia ->
                if (dia.id == diaObjetivo.id) {
                    dia.copy(ejercicios = dia.ejercicios + ejerciciosAgregados)
                } else {
                    dia
                }
            }

            rutinaRepository.updateRutina(rutinaObjetivo.copy(dias = diasActualizados))

            val nombresAgregados = ejerciciosAgregados.joinToString(", ") { it.ejercicio.nombre }
            val extraNuevos = if (nuevosEjerciciosCreados.isNotEmpty()) {
                "\n➕ Nuevos en catálogo: ${nuevosEjerciciosCreados.joinToString(", ")}"
            } else {
                ""
            }
            val prefijo = call.textoOpcional?.let { "$it\n\n" }.orEmpty()
            "${prefijo}✅ Se agregaron ($nombresAgregados) al día \"${diaObjetivo.nombre}\" de la rutina \"${rutinaObjetivo.nombre}\".$extraNuevos"
        } catch (e: Exception) {
            "No pude agregar los ejercicios a la rutina: ${e.message ?: "error desconocido"}"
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
                    val ejercicio = resolverOCrearEjercicio(ejDraft, mapPorId, mapPorNombre, nuevosEjerciciosCreados)
                        ?: return@mapIndexedNotNull null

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
            coachMensajeDao.insertMensaje(
                CoachMensajeEntity(
                    id = UUID.randomUUID().toString(),
                    esUsuario = false,
                    texto = "🧹 Listo, la app quedó en 0 (sin rutinas, sesiones ni historial). Pídeme que cree tu nueva rutina cuando quieras.",
                    fechaEpochMs = System.currentTimeMillis()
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
