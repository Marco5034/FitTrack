package com.example.fittrack.domain

import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.EjercicioRutina
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.GrupoMuscular
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.usecase.plan.BuildCoachContextUseCase
import com.example.fittrack.domain.usecase.plan.CalcularObjetivoSemanalEjercicioUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildCoachContextUseCaseTest {

    private val useCase = BuildCoachContextUseCase(CalcularObjetivoSemanalEjercicioUseCase())

    @Test
    fun `debe incluir rutina ciclos de 5 semanas y ultimas sesiones en el contexto`() {
        val pressBanca = Ejercicio(
            id = "ej1",
            nombre = "Press de Banca Plano",
            grupoMuscularPrincipal = GrupoMuscular.PECHO,
            equipamiento = Equipamiento.BARRA
        )
        val rutina = Rutina(
            id = "r1",
            nombre = "Torso Fuerza",
            dias = listOf(
                DiaRutina(
                    id = "d1",
                    nombre = "Día 1",
                    orden = 1,
                    ejercicios = listOf(
                        EjercicioRutina(
                            id = "er1",
                            ejercicio = pressBanca,
                            orden = 1,
                            seriesObjetivo = 3,
                            repsMinimasObjetivo = 8,
                            repsMaximasObjetivo = 12,
                            descansoObjetivoSegundos = 120
                        )
                    )
                )
            )
        )
        val sesion = SesionEntrenamiento(
            id = "s1",
            rutinaOrigenId = "r1",
            diaRutinaOrigenId = "d1",
            nombre = "Torso Fuerza - Día 1",
            estado = EstadoSesion.FINALIZADA,
            series = listOf(
                SerieRegistro("sr1", "ej1", 1, 135.0, 10, completada = true)
            )
        )

        val summary = useCase(
            rutinas = listOf(rutina),
            planActivo = null,
            sesiones = listOf(sesion),
            pesosCorporales = emptyList(),
            ejerciciosCatalogo = listOf(pressBanca),
            semanaActualVista = 2,
            configsPorEjercicio = emptyMap()
        )

        assertEquals(1, summary.totalSesionesFinalizadas)
        assertEquals(1, summary.totalEjerciciosEnRutina)
        assertTrue(summary.promptContext.contains("Press de Banca Plano"))
        assertTrue(summary.promptContext.contains("135 lb"))
        assertTrue(summary.promptContext.contains("Objetivo S2"))
    }
}
