package com.example.fittrack.domain.usecase.plan

import com.example.fittrack.domain.model.SerieRegistro

data class EvaluacionFinCiclo(
    val recomiendaSubirPeso: Boolean,
    val incrementoRecomendadoLbs: Double,
    val motivoRecomendacion: String
)

data class ObjetivoSemanalEjercicio(
    val numeroCiclo: Int,
    val numeroSemana: Int,
    val repsObjetivo: Int,
    val repsMetaCiclo: Int,
    val pesoObjetivoLbs: Double,
    val seriesObjetivo: Int,
    val volumenProyectadoLbs: Double,
    val volumenSemana1Lbs: Double,
    val incrementoPorcentualVolumen: Double,
    val proyeccionPorSemana: List<Pair<Int, Int>>,
    val ultimoPesoRegistradoLbs: Double?,
    val ultimasRepsRegistradas: Int?,
    val metaSemanaCumplida: Boolean,
    val metaCicloAlcanzada: Boolean,
    val esSemanaEvaluacion: Boolean
)

/**
 * Calcula la progresión individual de un ejercicio dentro de un ciclo de 5 semanas.
 * Principio: primero aumentar progresivamente las repeticiones manteniendo el mismo peso,
 * luego evaluar al finalizar la semana 5 si se recomienda incrementar +5 lb.
 */
class CalcularObjetivoSemanalEjercicioUseCase {

    operator fun invoke(
        numeroCiclo: Int = 1,
        numeroSemana: Int,
        repsBaseSemana1: Int,
        repsMeta: Int = repsBaseSemana1 + (DURACION_CICLO_SEMANAS - 1) * 2,
        incrementoRepsSemanal: Int,
        pesoBaseLbs: Double,
        seriesObjetivo: Int,
        ultimasSeriesRealizadas: List<SerieRegistro> = emptyList()
    ): ObjetivoSemanalEjercicio {
        val cicloSeguro = numeroCiclo.coerceAtLeast(1)
        val semanaSegura = numeroSemana.coerceIn(1, DURACION_CICLO_SEMANAS)
        val repsIniciales = repsBaseSemana1.coerceAtLeast(1)
        val metaSegura = repsMeta.coerceAtLeast(repsIniciales)
        val incremento = incrementoRepsSemanal.coerceAtLeast(0)
        val pesoSeguro = pesoBaseLbs.coerceAtLeast(0.0)
        val seriesSeguras = seriesObjetivo.coerceAtLeast(1)

        val proyeccion = (1..DURACION_CICLO_SEMANAS).map { semana ->
            val repsCalculadas = (repsIniciales + (semana - 1) * incremento).coerceAtMost(metaSegura)
            semana to repsCalculadas
        }

        val repsObjetivo = proyeccion[semanaSegura - 1].second
        val volumenSemana1 = seriesSeguras * repsIniciales * pesoSeguro
        val volumenProyectado = seriesSeguras * repsObjetivo * pesoSeguro
        val incrementoPorcentual = if (volumenSemana1 > 0.0) {
            ((volumenProyectado - volumenSemana1) / volumenSemana1) * 100.0
        } else {
            0.0
        }

        val seriesEfectivas = ultimasSeriesRealizadas.filter {
            it.completada && it.tipoSerie.cuentaParaVolumenEfectivo
        }
        val ultimoPeso = seriesEfectivas.maxOfOrNull { it.pesoUtilizadoLbs }
        val ultimasReps = seriesEfectivas.maxOfOrNull { it.repeticionesRealizadas }

        val cumplePeso = pesoSeguro <= 0.0 || seriesEfectivas.all { it.pesoUtilizadoLbs >= pesoSeguro }
        val metaSemanaCumplida = seriesEfectivas.isNotEmpty() &&
            seriesEfectivas.all { it.repeticionesRealizadas >= repsObjetivo } &&
            cumplePeso
        val metaCicloAlcanzada = seriesEfectivas.isNotEmpty() &&
            seriesEfectivas.all { it.repeticionesRealizadas >= metaSegura } &&
            cumplePeso

        return ObjetivoSemanalEjercicio(
            numeroCiclo = cicloSeguro,
            numeroSemana = semanaSegura,
            repsObjetivo = repsObjetivo,
            repsMetaCiclo = metaSegura,
            pesoObjetivoLbs = pesoSeguro,
            seriesObjetivo = seriesSeguras,
            volumenProyectadoLbs = volumenProyectado,
            volumenSemana1Lbs = volumenSemana1,
            incrementoPorcentualVolumen = incrementoPorcentual,
            proyeccionPorSemana = proyeccion,
            ultimoPesoRegistradoLbs = ultimoPeso,
            ultimasRepsRegistradas = ultimasReps,
            metaSemanaCumplida = metaSemanaCumplida,
            metaCicloAlcanzada = metaCicloAlcanzada,
            esSemanaEvaluacion = semanaSegura == DURACION_CICLO_SEMANAS
        )
    }

    fun evaluarFinDeCiclo(
        metaRepsAlcanzada: Boolean,
        tecnicaAdecuada: Boolean,
        sesionesCompletadas: Boolean
    ): EvaluacionFinCiclo {
        return if (metaRepsAlcanzada && tecnicaAdecuada && sesionesCompletadas) {
            EvaluacionFinCiclo(
                recomiendaSubirPeso = true,
                incrementoRecomendadoLbs = INCREMENTO_PESO_CICLO_LBS,
                motivoRecomendacion = "Alcanzaste la meta de repeticiones con técnica adecuada y sesiones completas. Se recomienda subir +5 lb e iniciar un nuevo ciclo."
            )
        } else {
            val faltantes = buildList {
                if (!metaRepsAlcanzada) add("alcanzar la meta de repeticiones")
                if (!tecnicaAdecuada) add("mantener técnica adecuada")
                if (!sesionesCompletadas) add("completar las sesiones correspondientes")
            }.joinToString(", ")

            EvaluacionFinCiclo(
                recomiendaSubirPeso = false,
                incrementoRecomendadoLbs = 0.0,
                motivoRecomendacion = "Mantén el peso actual y continúa progresando en repeticiones (pendiente: $faltantes)."
            )
        }
    }

    companion object {
        const val DURACION_CICLO_SEMANAS = 5
        const val INCREMENTO_PESO_CICLO_LBS = 5.0
    }
}
