package com.example.fittrack.domain.usecase.plan

import com.example.fittrack.data.local.preferences.EjercicioProgresionConfig
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.Planificacion
import com.example.fittrack.domain.model.RegistroPesoCorporal
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.model.SesionEntrenamiento
import java.util.Locale

data class CoachContextSummary(
    val promptContext: String,
    val totalSesionesFinalizadas: Int,
    val totalEjerciciosEnRutina: Int
)

/**
 * Construye el contexto real de progreso del usuario en FitTrack para el Entrenador Virtual IA.
 */
class BuildCoachContextUseCase(
    private val calcularObjetivoSemanalEjercicioUseCase: CalcularObjetivoSemanalEjercicioUseCase
) {
    operator fun invoke(
        rutinas: List<Rutina>,
        planActivo: Planificacion?,
        sesiones: List<SesionEntrenamiento>,
        pesosCorporales: List<RegistroPesoCorporal>,
        ejerciciosCatalogo: List<Ejercicio>,
        semanaActualVista: Int,
        configsPorEjercicio: Map<String, EjercicioProgresionConfig>
    ): CoachContextSummary {
        val sesionesFinalizadas = sesiones
            .filter { it.estado == EstadoSesion.FINALIZADA }
            .sortedByDescending { it.fechaInicioEpochMs }

        val mapEjercicios = ejerciciosCatalogo.associateBy { it.id }
        val rutinaActiva = planActivo?.let { plan -> rutinas.find { it.id == plan.rutinaBaseId } }
            ?: rutinas.firstOrNull()

        val sb = StringBuilder()
        sb.appendLine("Eres el Entrenador Virtual de FitTrack. Responde siempre en español, de forma clara, motivadora y práctica.")
        sb.appendLine("Reglas del sistema de progresión del usuario:")
        sb.appendLine("- Cada ciclo dura 5 semanas. Primero se progresan las repeticiones manteniendo el mismo peso.")
        sb.appendLine("- Solo al terminar la semana 5 se evalúa si conviene subir +5 lb (si alcanzó la meta de reps, mantuvo buena técnica y completó las sesiones).")
        sb.appendLine("- Si el usuario te pide crear una rutina nueva, usa crear_rutina. Si te pide agregar o añadir ejercicios dentro de una rutina existente, usa agregar_ejercicios_rutina indicando el nombre_rutina (o rutina_id) y dia_nombre.")
        sb.appendLine("- Si el usuario reporta una molestia, dolor o imprevisto y quiere rotar o intercambiar su entrenamiento de un día de la semana a otro (ej. LUNES con MIERCOLES), usa rotar_rutina.")
        sb.appendLine("- Si el ejercicio existe en el catálogo, usa su ejercicio_id; si el usuario menciona un ejercicio que NO está en el catálogo (como ejercicios en casa), inclúyelo igual pasando nombre_ejercicio, grupo_muscular y equipamiento para registrarlo automáticamente.")
        sb.appendLine("- Nunca inventes datos que no estén en este resumen. Si falta información, dilo claramente.")
        sb.appendLine()

        val pesoCorporalActual = pesosCorporales.firstOrNull()?.pesoLbs
        sb.appendLine("=== RESUMEN GENERAL ===")
        sb.appendLine("- Entrenamientos finalizados: ${sesionesFinalizadas.size}")
        sb.appendLine("- Peso corporal actual: ${pesoCorporalActual?.let { "${formatear(it)} lb" } ?: "No registrado"}")
        sb.appendLine("- Semana seleccionada del ciclo: $semanaActualVista de 5")
        sb.appendLine()

        var totalEjercicios = 0
        if (rutinaActiva != null) {
            val incrementoGlobal = planActivo?.semanas
                ?.firstOrNull()?.progresionAplicada?.incrementoReps ?: 2
            sb.appendLine("=== RUTINA Y CICLOS DE 5 SEMANAS (${rutinaActiva.nombre}) ===")
            rutinaActiva.dias.forEach { dia ->
                sb.appendLine("Día: ${dia.nombre}")
                dia.ejercicios.forEach { ejRutina ->
                    totalEjercicios++
                    val ejId = ejRutina.ejercicio.id
                    val cfg = configsPorEjercicio[ejId]
                    val ultimasSeries = sesionesFinalizadas
                        .firstOrNull { s -> s.series.any { it.ejercicioId == ejId && it.completada && it.tipoSerie.cuentaParaVolumenEfectivo } }
                        ?.series
                        ?.filter { it.ejercicioId == ejId && it.completada && it.tipoSerie.cuentaParaVolumenEfectivo }
                        .orEmpty()

                    val ultimoPeso = ultimasSeries.maxOfOrNull { it.pesoUtilizadoLbs }
                    val pesoBase = cfg?.pesoBaseLbs ?: ultimoPeso ?: 0.0
                    val repsBase = cfg?.repsBase ?: ejRutina.repsMinimasObjetivo.coerceAtLeast(1)
                    val incremento = cfg?.incrementoReps ?: incrementoGlobal
                    val repsMetaDefault = (repsBase + 4 * incremento).coerceAtLeast(ejRutina.repsMaximasObjetivo)
                    val repsMeta = (cfg?.repsMeta ?: repsMetaDefault).coerceAtLeast(repsBase)
                    val ciclo = cfg?.numeroCiclo ?: 1

                    val objetivo = calcularObjetivoSemanalEjercicioUseCase(
                        numeroCiclo = ciclo,
                        numeroSemana = semanaActualVista,
                        repsBaseSemana1 = repsBase,
                        repsMeta = repsMeta,
                        incrementoRepsSemanal = incremento,
                        pesoBaseLbs = pesoBase,
                        seriesObjetivo = ejRutina.seriesObjetivo,
                        ultimasSeriesRealizadas = ultimasSeries
                    )

                    val ultimoRegistro = if (objetivo.ultimasRepsRegistradas != null) {
                        "último registro: ${objetivo.ultimasRepsRegistradas} reps @ ${formatear(objetivo.ultimoPesoRegistradoLbs ?: 0.0)} lb"
                    } else {
                        "sin registros recientes"
                    }

                    sb.appendLine(
                        "  * ${ejRutina.ejercicio.nombre} | Ciclo $ciclo | Peso: ${formatear(pesoBase)} lb | " +
                            "Objetivo S$semanaActualVista: ${ejRutina.seriesObjetivo}x${objetivo.repsObjetivo} reps (Meta ciclo: $repsMeta, +$incremento/sem) | " +
                            "$ultimoRegistro | Meta semana cumplida: ${if (objetivo.metaSemanaCumplida) "Sí" else "No"}"
                    )

                    cfg?.historialCiclos?.take(3)?.forEach { reg ->
                        sb.appendLine(
                            "    - Historial Ciclo ${reg.numeroCiclo}: ${formatear(reg.pesoLbs)} lb, ${reg.repsIniciales}->${reg.repsMeta} reps (logrado ${reg.repsLogradas}), " +
                                if (reg.subioPeso) "subió +5 lb" else "mantuvo peso"
                        )
                    }
                }
            }
            sb.appendLine()
        } else {
            sb.appendLine("=== RUTINA ===")
            sb.appendLine("El usuario aún no tiene rutinas creadas.")
            sb.appendLine()
        }

        sb.appendLine("=== ÚLTIMAS SESIONES FINALIZADAS ===")
        if (sesionesFinalizadas.isEmpty()) {
            sb.appendLine("Sin sesiones finalizadas todavía.")
        } else {
            sesionesFinalizadas.take(5).forEach { sesion ->
                sb.appendLine("- ${sesion.nombre}:")
                sesion.series
                    .filter { it.completada && it.tipoSerie.cuentaParaVolumenEfectivo }
                    .groupBy { it.ejercicioId }
                    .forEach { (ejId, seriesEj) ->
                        val nombreEj = mapEjercicios[ejId]?.nombre ?: ejId
                        val resumenSeries = seriesEj.joinToString(", ") {
                            "${formatear(it.pesoUtilizadoLbs)}lb x ${it.repeticionesRealizadas}"
                        }
                        sb.appendLine("  * $nombreEj: $resumenSeries")
                    }
            }
        }

        sb.appendLine()
        sb.appendLine("=== RUTINAS EXISTENTES ===")
        if (rutinas.isEmpty()) {
            sb.appendLine("Ninguna rutina creada.")
        } else {
            rutinas.forEach { r ->
                val nombresDias = r.dias.joinToString(", ") { it.nombre }
                sb.appendLine("- ${r.id} | ${r.nombre} | Días: $nombresDias")
            }
        }

        sb.appendLine()
        sb.appendLine("=== CATÁLOGO DE EJERCICIOS DISPONIBLES (id | nombre | grupo) ===")
        ejerciciosCatalogo.forEach { ej ->
            sb.appendLine("- ${ej.id} | ${ej.nombre} | ${ej.grupoMuscularPrincipal.name}")
        }

        return CoachContextSummary(
            promptContext = sb.toString().trim(),
            totalSesionesFinalizadas = sesionesFinalizadas.size,
            totalEjerciciosEnRutina = totalEjercicios
        )
    }

    private fun formatear(valor: Double): String {
        return if (valor % 1.0 == 0.0) valor.toInt().toString()
        else String.format(Locale.US, "%.1f", valor)
    }
}
