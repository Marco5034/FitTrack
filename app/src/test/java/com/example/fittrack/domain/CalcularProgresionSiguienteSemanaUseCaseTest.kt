package com.example.fittrack.domain

import com.example.fittrack.domain.model.ProgresionCarga
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.TipoProgresion
import com.example.fittrack.domain.model.TipoSerie
import com.example.fittrack.domain.usecase.plan.CalcularProgresionSiguienteSemanaUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class CalcularProgresionSiguienteSemanaUseCaseTest {

    private val useCase = CalcularProgresionSiguienteSemanaUseCase()

    @Test
    fun `dado cumplimiento total de reps en incremento lineal debe sumar peso`() {
        val series = listOf(
            SerieRegistro("1", "ex1", 1, 100.0, 10, completada = true, tipoSerie = TipoSerie.EFECTIVA),
            SerieRegistro("2", "ex1", 2, 100.0, 10, completada = true, tipoSerie = TipoSerie.EFECTIVA)
        )
        val progresion = ProgresionCarga("p1", TipoProgresion.LINEAL_PESO, incrementoPesoLbs = 5.0)

        val nuevoPeso = useCase(
            seriesUltimaSemana = series,
            repsMaximasObjetivo = 10,
            pesoActualLbs = 100.0,
            progresion = progresion
        )

        assertEquals(105.0, nuevoPeso, 0.01)
    }

    @Test
    fun `dado incumplimiento de reps no debe incrementar peso`() {
        val series = listOf(
            SerieRegistro("1", "ex1", 1, 100.0, 10, completada = true, tipoSerie = TipoSerie.EFECTIVA),
            SerieRegistro("2", "ex1", 2, 100.0, 8, completada = true, tipoSerie = TipoSerie.EFECTIVA) // Solo 8 de 10
        )
        val progresion = ProgresionCarga("p1", TipoProgresion.LINEAL_PESO, incrementoPesoLbs = 5.0)

        val nuevoPeso = useCase(
            seriesUltimaSemana = series,
            repsMaximasObjetivo = 10,
            pesoActualLbs = 100.0,
            progresion = progresion
        )

        assertEquals(100.0, nuevoPeso, 0.01)
    }
}
