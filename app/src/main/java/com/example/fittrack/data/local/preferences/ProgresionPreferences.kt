package com.example.fittrack.data.local.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class RegistroCicloEjercicio(
    val numeroCiclo: Int,
    val pesoLbs: Double,
    val repsIniciales: Int,
    val repsMeta: Int,
    val repsLogradas: Int,
    val subioPeso: Boolean,
    val fechaFinEpochMs: Long
)

data class EjercicioProgresionConfig(
    val numeroCiclo: Int = 1,
    val semanaActual: Int = 1,
    val pesoBaseLbs: Double? = null,
    val repsBase: Int? = null,
    val repsMeta: Int? = null,
    val incrementoReps: Int? = null,
    val historialCiclos: List<RegistroCicloEjercicio> = emptyList()
)

data class ProgresionPrefsState(
    val semanaVistaGlobal: Int = 1,
    val configsPorEjercicio: Map<String, EjercicioProgresionConfig> = emptyMap()
)

@Singleton
class ProgresionPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<ProgresionPrefsState> = _state.asStateFlow()

    fun setSemanaSeleccionada(semana: Int) {
        val segura = semana.coerceIn(1, 5)
        prefs.edit().putInt(KEY_SEMANA_SELECCIONADA, segura).apply()
        _state.value = _state.value.copy(semanaVistaGlobal = segura)
    }

    fun guardarConfigEjercicio(
        ejercicioId: String,
        pesoBaseLbs: Double?,
        repsBase: Int?,
        repsMeta: Int?,
        incrementoReps: Int?
    ) {
        val updated = _state.value.configsPorEjercicio.toMutableMap()
        val prev = updated[ejercicioId] ?: EjercicioProgresionConfig()
        if (pesoBaseLbs == null && repsBase == null && repsMeta == null && incrementoReps == null && prev.historialCiclos.isEmpty() && prev.numeroCiclo == 1) {
            updated.remove(ejercicioId)
        } else {
            updated[ejercicioId] = prev.copy(
                pesoBaseLbs = pesoBaseLbs,
                repsBase = repsBase,
                repsMeta = repsMeta,
                incrementoReps = incrementoReps
            )
        }
        saveConfigsMap(updated)
        _state.value = _state.value.copy(configsPorEjercicio = updated)
    }

    fun iniciarNuevoCicloEjercicio(
        ejercicioId: String,
        registroCicloAnterior: RegistroCicloEjercicio,
        nuevoPesoBaseLbs: Double,
        nuevaBaseReps: Int,
        nuevaMetaReps: Int,
        incrementoReps: Int
    ) {
        val updated = _state.value.configsPorEjercicio.toMutableMap()
        val prev = updated[ejercicioId] ?: EjercicioProgresionConfig()
        updated[ejercicioId] = prev.copy(
            numeroCiclo = prev.numeroCiclo + 1,
            semanaActual = 1,
            pesoBaseLbs = nuevoPesoBaseLbs,
            repsBase = nuevaBaseReps,
            repsMeta = nuevaMetaReps,
            incrementoReps = incrementoReps,
            historialCiclos = listOf(registroCicloAnterior) + prev.historialCiclos
        )
        saveConfigsMap(updated)
        _state.value = _state.value.copy(configsPorEjercicio = updated)
    }

    fun limpiarTodo() {
        prefs.edit().clear().apply()
        _state.value = ProgresionPrefsState()
    }

    private fun loadState(): ProgresionPrefsState {
        val semana = prefs.getInt(KEY_SEMANA_SELECCIONADA, 1).coerceIn(1, 5)
        val rawJson = prefs.getString(KEY_EJERCICIOS_CONFIG, null)
        val configs = mutableMapOf<String, EjercicioProgresionConfig>()
        if (!rawJson.isNullOrBlank()) {
            runCatching {
                val root = JSONObject(rawJson)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.getJSONObject(key)
                    val historial = mutableListOf<RegistroCicloEjercicio>()
                    if (obj.has("historialCiclos")) {
                        val arr = obj.getJSONArray("historialCiclos")
                        for (i in 0 until arr.length()) {
                            val item = arr.getJSONObject(i)
                            historial.add(
                                RegistroCicloEjercicio(
                                    numeroCiclo = item.optInt("numeroCiclo", 1),
                                    pesoLbs = item.optDouble("pesoLbs", 0.0),
                                    repsIniciales = item.optInt("repsIniciales", 8),
                                    repsMeta = item.optInt("repsMeta", 12),
                                    repsLogradas = item.optInt("repsLogradas", 0),
                                    subioPeso = item.optBoolean("subioPeso", false),
                                    fechaFinEpochMs = item.optLong("fechaFinEpochMs", 0L)
                                )
                            )
                        }
                    }
                    configs[key] = EjercicioProgresionConfig(
                        numeroCiclo = obj.optInt("numeroCiclo", 1).coerceAtLeast(1),
                        semanaActual = obj.optInt("semanaActual", 1).coerceIn(1, 5),
                        pesoBaseLbs = if (obj.has("pesoBaseLbs")) obj.getDouble("pesoBaseLbs") else null,
                        repsBase = if (obj.has("repsBase")) obj.getInt("repsBase") else null,
                        repsMeta = if (obj.has("repsMeta")) obj.getInt("repsMeta") else null,
                        incrementoReps = if (obj.has("incrementoReps")) obj.getInt("incrementoReps") else null,
                        historialCiclos = historial
                    )
                }
            }
        }
        return ProgresionPrefsState(
            semanaVistaGlobal = semana,
            configsPorEjercicio = configs
        )
    }

    private fun saveConfigsMap(configs: Map<String, EjercicioProgresionConfig>) {
        val root = JSONObject()
        configs.forEach { (id, cfg) ->
            val obj = JSONObject()
            obj.put("numeroCiclo", cfg.numeroCiclo)
            obj.put("semanaActual", cfg.semanaActual)
            cfg.pesoBaseLbs?.let { obj.put("pesoBaseLbs", it) }
            cfg.repsBase?.let { obj.put("repsBase", it) }
            cfg.repsMeta?.let { obj.put("repsMeta", it) }
            cfg.incrementoReps?.let { obj.put("incrementoReps", it) }
            if (cfg.historialCiclos.isNotEmpty()) {
                val arr = JSONArray()
                cfg.historialCiclos.forEach { reg ->
                    val item = JSONObject()
                    item.put("numeroCiclo", reg.numeroCiclo)
                    item.put("pesoLbs", reg.pesoLbs)
                    item.put("repsIniciales", reg.repsIniciales)
                    item.put("repsMeta", reg.repsMeta)
                    item.put("repsLogradas", reg.repsLogradas)
                    item.put("subioPeso", reg.subioPeso)
                    item.put("fechaFinEpochMs", reg.fechaFinEpochMs)
                    arr.put(item)
                }
                obj.put("historialCiclos", arr)
            }
            root.put(id, obj)
        }
        prefs.edit().putString(KEY_EJERCICIOS_CONFIG, root.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "fittrack_progresion_prefs"
        private const val KEY_SEMANA_SELECCIONADA = "semana_seleccionada"
        private const val KEY_EJERCICIOS_CONFIG = "ejercicios_config_json"
    }
}
