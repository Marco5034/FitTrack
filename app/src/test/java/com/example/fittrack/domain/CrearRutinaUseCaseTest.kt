package com.example.fittrack.domain

import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.usecase.routine.CrearRutinaUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CrearRutinaUseCaseTest {

    private class FakeRutinaRepository : RutinaRepository {
        val rutinas = mutableListOf<Rutina>()
        override fun getRutinas(): Flow<List<Rutina>> = flowOf(rutinas)
        override fun getRutinaById(id: String): Flow<Rutina?> = flowOf(rutinas.find { it.id == id })
        override suspend fun insertRutina(rutina: Rutina) { rutinas.add(rutina) }
        override suspend fun updateRutina(rutina: Rutina) {}
        override suspend fun deleteRutina(id: String) {}
    }

    @Test
    fun `dada rutina valida debe guardar exitosamente`() = runBlocking {
        val repo = FakeRutinaRepository()
        val useCase = CrearRutinaUseCase(repo)

        val rutina = Rutina(
            id = "r1",
            nombre = "Rutina Torso Pierna",
            dias = listOf(DiaRutina("d1", "Día 1: Torso", 1))
        )

        useCase(rutina)

        assertEquals(1, repo.rutinas.size)
        assertEquals("Rutina Torso Pierna", repo.rutinas.first().nombre)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `dada rutina sin dias debe lanzar excepcion`() = runBlocking {
        val repo = FakeRutinaRepository()
        val useCase = CrearRutinaUseCase(repo)

        val rutinaInvalida = Rutina(id = "r1", nombre = "Invalida", dias = emptyList())
        useCase(rutinaInvalida)
    }
}
