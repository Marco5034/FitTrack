package com.example.fittrack.domain

import com.example.fittrack.domain.usecase.analytics.Calcular1RMEstimadoUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class Calcular1RMEstimadoUseCaseTest {

    private val useCase = Calcular1RMEstimadoUseCase()

    @Test
    fun `dado 1 repeticion debe retornar el peso exacto`() {
        val resultado = useCase(pesoLbs = 225.0, repeticiones = 1)
        assertEquals(225.0, resultado, 0.01)
    }

    @Test
    fun `dado 10 repeticiones con 100 lbs debe calcular 1RM Epley correctamente`() {
        // 1RM = 100 * (1 + 10 / 30) = 100 * (1.3333) = 133.3 lbs
        val resultado = useCase(pesoLbs = 100.0, repeticiones = 10)
        assertEquals(133.3, resultado, 0.1)
    }

    @Test
    fun `dado peso o repeticiones invalidas debe retornar 0`() {
        assertEquals(0.0, useCase(pesoLbs = -50.0, repeticiones = 10), 0.01)
        assertEquals(0.0, useCase(pesoLbs = 100.0, repeticiones = 0), 0.01)
    }
}
