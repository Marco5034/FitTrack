package com.example.fittrack.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class CoachChatMessage(
    val id: String,
    val esUsuario: Boolean,
    val texto: String
)

data class CrearEjercicioDraft(
    val ejercicioId: String,
    val nombreEjercicio: String,
    val grupoMuscular: String,
    val equipamiento: String,
    val series: Int,
    val repsMin: Int,
    val repsMax: Int,
    val descansoSegundos: Int
)

data class CrearDiaDraft(
    val nombre: String,
    val ejercicios: List<CrearEjercicioDraft>
)

sealed interface GeminiCoachReply {
    data class TextReply(val texto: String) : GeminiCoachReply
    data class CreateRoutineCall(
        val nombre: String,
        val descripcion: String,
        val dias: List<CrearDiaDraft>,
        val textoOpcional: String?
    ) : GeminiCoachReply
}

@Singleton
class GeminiCoachService @Inject constructor() {

    suspend fun enviarMensaje(
        apiKey: String,
        systemContext: String,
        historial: List<CoachChatMessage>,
        nuevoMensajeUsuario: String
    ): Result<GeminiCoachReply> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$apiKey"
            val payload = buildRequestPayload(systemContext, historial, nuevoMensajeUsuario)

            var ultimoError: Throwable? = null
            for (intento in 0..1) {
                val url = URL(endpoint)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }

                try {
                    OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(payload.toString())
                        writer.flush()
                    }

                    val statusCode = connection.responseCode
                    val stream = if (statusCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }
                    val responseBody = stream?.use { input ->
                        BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
                    }.orEmpty()

                    if (statusCode in 200..299) {
                        return@runCatching parseResponse(responseBody)
                    }

                    val errorMsg = runCatching {
                        JSONObject(responseBody).optJSONObject("error")?.optString("message")
                    }.getOrNull()
                    val ex = IllegalStateException(
                        errorMsg?.takeIf { it.isNotBlank() }
                            ?: "Error de Gemini API (HTTP $statusCode)"
                    )
                    if (statusCode == 503 && intento == 0) {
                        ultimoError = ex
                        delay(1500)
                        continue
                    }
                    throw ex
                } finally {
                    connection.disconnect()
                }
            }
            throw (ultimoError ?: IllegalStateException("Error al conectar con Gemini API"))
        }
    }

    private fun buildRequestPayload(
        systemContext: String,
        historial: List<CoachChatMessage>,
        nuevoMensajeUsuario: String
    ): JSONObject {
        val contents = JSONArray()

        historial.takeLast(6).forEach { msg ->
            contents.put(
                JSONObject().apply {
                    put("role", if (msg.esUsuario) "user" else "model")
                    put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", msg.texto))
                    )
                }
            )
        }

        contents.put(
            JSONObject().apply {
                put("role", "user")
                put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", nuevoMensajeUsuario))
                )
            }
        )

        return JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemContext))
                )
            )
            put("contents", contents)
            put("tools", buildToolsDeclaration())
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.6)
                    put("maxOutputTokens", 650)
                }
            )
        }
    }

    private fun buildToolsDeclaration(): JSONArray {
        val ejercicioSchema = JSONObject().apply {
            put("type", "OBJECT")
            put(
                "properties",
                JSONObject().apply {
                    put("ejercicio_id", JSONObject().put("type", "STRING").put("description", "ID del ejercicio si existe en el catálogo"))
                    put("nombre_ejercicio", JSONObject().put("type", "STRING").put("description", "Nombre del ejercicio (obligatorio si es nuevo o en casa)"))
                    put("grupo_muscular", JSONObject().put("type", "STRING").put("description", "PECHO, ESPALDA, HOMBROS, BICEPS, TRICEPS, CUADRICEPS, ISQUIOS, GEMELOS, GLUTEOS, ABDOMEN, ANTEBRAZO, CUERPO_COMPLETO u OTRO"))
                    put("equipamiento", JSONObject().put("type", "STRING").put("description", "BARRA, MANCUERNA, POLEA, MAQUINA, PESO_CORPORAL, KETTLEBELL, BANDA_RESISTENCIA u OTRO"))
                    put("series", JSONObject().put("type", "INTEGER").put("description", "Número de series objetivo (ej. 3 o 4)"))
                    put("reps_min", JSONObject().put("type", "INTEGER").put("description", "Repeticiones mínimas objetivo (ej. 8)"))
                    put("reps_max", JSONObject().put("type", "INTEGER").put("description", "Repeticiones máximas objetivo (ej. 12)"))
                    put("descanso_segundos", JSONObject().put("type", "INTEGER").put("description", "Descanso en segundos (ej. 90 o 120)"))
                }
            )
            put("required", JSONArray().put("series").put("reps_min").put("reps_max"))
        }

        val diaSchema = JSONObject().apply {
            put("type", "OBJECT")
            put(
                "properties",
                JSONObject().apply {
                    put("nombre", JSONObject().put("type", "STRING").put("description", "Nombre del día (ej. Día 1: Pecho y Tríceps)"))
                    put(
                        "ejercicios",
                        JSONObject().apply {
                            put("type", "ARRAY")
                            put("items", ejercicioSchema)
                        }
                    )
                }
            )
            put("required", JSONArray().put("nombre").put("ejercicios"))
        }

        val paramsSchema = JSONObject().apply {
            put("type", "OBJECT")
            put(
                "properties",
                JSONObject().apply {
                    put("nombre", JSONObject().put("type", "STRING").put("description", "Nombre de la rutina"))
                    put("descripcion", JSONObject().put("type", "STRING").put("description", "Breve descripción de la rutina"))
                    put(
                        "dias",
                        JSONObject().apply {
                            put("type", "ARRAY")
                            put("items", diaSchema)
                        }
                    )
                }
            )
            put("required", JSONArray().put("nombre").put("dias"))
        }

        val crearRutinaDecl = JSONObject().apply {
            put("name", "crear_rutina")
            put("description", "Crea y guarda una nueva rutina de entrenamiento en FitTrack usando ejercicios del catálogo.")
            put("parameters", paramsSchema)
        }

        return JSONArray().put(
            JSONObject().put("functionDeclarations", JSONArray().put(crearRutinaDecl))
        )
    }

    private fun parseResponse(responseBody: String): GeminiCoachReply {
        val root = JSONObject(responseBody)
        val candidates = root.optJSONArray("candidates")
            ?: throw IllegalStateException("La IA no devolvió respuesta.")
        if (candidates.length() == 0) {
            throw IllegalStateException("La IA devolvió una respuesta vacía.")
        }
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")
            ?.optJSONArray("parts")
            ?: throw IllegalStateException("Formato de respuesta inesperado.")

        val textParts = mutableListOf<String>()
        var routineCall: GeminiCoachReply.CreateRoutineCall? = null

        for (i in 0 until parts.length()) {
            val part = parts.getJSONObject(i)
            val partText = part.optString("text", "")
            if (partText.isNotBlank()) {
                textParts.add(partText.trim())
            }
            val fc = part.optJSONObject("functionCall")
            if (fc != null && fc.optString("name") == "crear_rutina") {
                val args = fc.optJSONObject("args") ?: JSONObject()
                routineCall = parseCreateRoutineArgs(args, textParts.joinToString("\n").ifBlank { null })
            }
        }

        if (routineCall != null) {
            return routineCall
        }

        val texto = textParts.joinToString("\n").trim()
        if (texto.isBlank()) {
            throw IllegalStateException("No se recibió texto de la IA.")
        }
        return GeminiCoachReply.TextReply(texto)
    }

    private fun parseCreateRoutineArgs(
        args: JSONObject,
        textoOpcional: String?
    ): GeminiCoachReply.CreateRoutineCall {
        val nombre = args.optString("nombre", "Rutina IA").ifBlank { "Rutina IA" }
        val descripcion = args.optString("descripcion", "")
        val diasArr = args.optJSONArray("dias") ?: JSONArray()
        val dias = mutableListOf<CrearDiaDraft>()

        for (i in 0 until diasArr.length()) {
            val diaObj = diasArr.getJSONObject(i)
            val diaNombre = diaObj.optString("nombre", "Día ${i + 1}").ifBlank { "Día ${i + 1}" }
            val ejsArr = diaObj.optJSONArray("ejercicios") ?: JSONArray()
            val ejercicios = mutableListOf<CrearEjercicioDraft>()

            for (j in 0 until ejsArr.length()) {
                val ejObj = ejsArr.getJSONObject(j)
                val ejId = ejObj.optString("ejercicio_id", "").trim()
                val nombreEj = ejObj.optString("nombre_ejercicio", "").trim()
                if (ejId.isNotBlank() || nombreEj.isNotBlank()) {
                    val repsMin = ejObj.optInt("reps_min", 8).coerceAtLeast(1)
                    val repsMax = ejObj.optInt("reps_max", 12).coerceAtLeast(repsMin)
                    ejercicios.add(
                        CrearEjercicioDraft(
                            ejercicioId = ejId,
                            nombreEjercicio = nombreEj,
                            grupoMuscular = ejObj.optString("grupo_muscular", "OTRO").trim(),
                            equipamiento = ejObj.optString("equipamiento", "OTRO").trim(),
                            series = ejObj.optInt("series", 3).coerceIn(1, 10),
                            repsMin = repsMin,
                            repsMax = repsMax,
                            descansoSegundos = ejObj.optInt("descanso_segundos", 90).coerceIn(15, 300)
                        )
                    )
                }
            }
            dias.add(CrearDiaDraft(nombre = diaNombre, ejercicios = ejercicios))
        }

        return GeminiCoachReply.CreateRoutineCall(
            nombre = nombre,
            descripcion = descripcion,
            dias = dias,
            textoOpcional = textoOpcional
        )
    }
}
