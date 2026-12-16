package com.example.fittrack.domain

import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.model.TipoSerie
import com.example.fittrack.domain.usecase.analytics.CalcularVolumenTotalSesionUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class CalcularVolumenTotalSesionUseCaseTest {

    private val useCase = CalcularVolumenTotalSesionUseCase()

    @Test
    fun `debe calcular el volumen total solo de series completadas y efectivas`() {
        val series = listOf(
            // Serie 1: Calentamiento (No debe contar)
            SerieRegistro("1", "ex1", 1, 100.0, 10, completada = true, tipoSerie = TipoSerie.CALENTAMIENTO),
            // Serie 2: Efectiva completada (100 lbs * 10 reps = 1000 lbs)
            SerieRegistro("2", "ex1", 2, 100.0, 10, completada = true, tipoSerie = TipoSerie.EFECTIVA),
            // Serie 3: Efectiva no completada (No debe contar)
            SerieRegistro("3", "ex1", 3, 100.0, 10, completada = false, tipoSerie = TipoSerie.EFECTIVA),
            // Serie 4: Fallo completada (120 lbs * 8 reps = 960 lbs)
            SerieRegistro("4", "ex1", 4, 120.0, 8, completada = true, tipoSerie = TipoSerie.FALLO)
        )

        val sesion = SesionEntrenamiento(
            id = "s1",
            rutinaOrigenId = "r1",
            diaRutinaOrigenId = "d1",
            nombre = "Entrenamiento de Prueba",
            estado = EstadoSesion.EN_PROCESO,
            series = series
        )

        val volumenTotal = useCase(sesion)
        // 1000 + 960 = 1960.0 lbs
        assertEquals(1960.0, volumenTotal, 0.01)
    }
}
