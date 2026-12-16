package com.example.fittrack.domain.usecase.plan

import com.example.fittrack.domain.model.ProgresionCarga
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.TipoProgresion

class CalcularProgresionSiguienteSemanaUseCase {
    operator fun invoke(
        seriesUltimaSemana: List<SerieRegistro>,
        repsMaximasObjetivo: Int,
        pesoActualLbs: Double,
        progresion: ProgresionCarga
    ): Double {
        val seriesEfectivas = seriesUltimaSemana.filter { it.completada && it.tipoSerie.cuentaParaVolumenEfectivo }
        if (seriesEfectivas.isEmpty()) return pesoActualLbs

        val todasCumplieronMaxReps = seriesEfectivas.all { it.repeticionesRealizadas >= repsMaximasObjetivo }

        return if (todasCumplieronMaxReps) {
            when (progresion.tipoProgresion) {
                TipoProgresion.LINEAL_PESO -> pesoActualLbs + progresion.incrementoPesoLbs
                TipoProgresion.PORCENTUAL -> pesoActualLbs * (1.0 + (progresion.porcentajeIncremento / 100.0))
                TipoProgresion.INCREMENTO_REPS -> pesoActualLbs // En incremento de reps, el peso no sube hasta alcanzar el límite
                TipoProgresion.MANUAL -> pesoActualLbs
            }
        } else {
            pesoActualLbs
        }
    }
}
