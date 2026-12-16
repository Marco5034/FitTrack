package com.example.fittrack.domain

import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.TipoSerie
import com.example.fittrack.domain.usecase.plan.CalcularObjetivoSemanalEjercicioUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcularObjetivoSemanalEjercicioUseCaseTest {

    private val useCase = CalcularObjetivoSemanalEjercicioUseCase()

    @Test
    fun `ciclo de 5 semanas con incremento +2 reps y meta 14 debe proyectar 5 semanas manteniendo peso`() {
        val semana1 = useCase(
            numeroCiclo = 1,
            numeroSemana = 1,
            repsBaseSemana1 = 8,
            repsMeta = 14,
            incrementoRepsSemanal = 2,
            pesoBaseLbs = 100.0,
            seriesObjetivo = 3
        )
        val semana5 = useCase(
            numeroCiclo = 1,
            numeroSemana = 5,
            repsBaseSemana1 = 8,
            repsMeta = 14,
            incrementoRepsSemanal = 2,
            pesoBaseLbs = 100.0,
            seriesObjetivo = 3
        )

        assertEquals(8, semana1.repsObjetivo)
        assertEquals(14, semana5.repsObjetivo)
        assertEquals(100.0, semana5.pesoObjetivoLbs, 0.01)
        assertTrue(semana5.esSemanaEvaluacion)
        assertFalse(semana1.esSemanaEvaluacion)
        assertEquals(listOf(1 to 8, 2 to 10, 3 to 12, 4 to 14, 5 to 14), semana5.proyeccionPorSemana)
    }

    @Test
    fun `cuando las series efectivas alcanzan la meta del ciclo debe marcar metaCicloAlcanzada`() {
        val series = listOf(
            SerieRegistro("s1", "ej1", 1, 135.0, 12, completada = true, tipoSerie = TipoSerie.EFECTIVA),
            SerieRegistro("s2", "ej1", 2, 135.0, 12, completada = true, tipoSerie = TipoSerie.EFECTIVA)
        )

        val resultado = useCase(
            numeroCiclo = 1,
            numeroSemana = 5,
            repsBaseSemana1 = 8,
            repsMeta = 12,
            incrementoRepsSemanal = 1,
            pesoBaseLbs = 135.0,
            seriesObjetivo = 2,
            ultimasSeriesRealizadas = series
        )

        assertTrue(resultado.metaSemanaCumplida)
        assertTrue(resultado.metaCicloAlcanzada)
        assertEquals(135.0, resultado.ultimoPesoRegistradoLbs ?: 0.0, 0.01)
        assertEquals(12, resultado.ultimasRepsRegistradas)
    }

    @Test
    fun `evaluacion fin de ciclo solo recomienda subir 5 lb si cumple meta tecnica y sesiones`() {
        val recomendada = useCase.evaluarFinDeCiclo(
            metaRepsAlcanzada = true,
            tecnicaAdecuada = true,
            sesionesCompletadas = true
        )
        assertTrue(recomendada.recomiendaSubirPeso)
        assertEquals(5.0, recomendada.incrementoRecomendadoLbs, 0.01)

        val sinTecnica = useCase.evaluarFinDeCiclo(
            metaRepsAlcanzada = true,
            tecnicaAdecuada = false,
            sesionesCompletadas = true
        )
        assertFalse(sinTecnica.recomiendaSubirPeso)
        assertEquals(0.0, sinTecnica.incrementoRecomendadoLbs, 0.01)
    }
}
