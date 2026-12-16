package com.example.fittrack.data.repository

import com.example.fittrack.data.local.database.dao.EjercicioDao
import com.example.fittrack.data.mapper.toDomain
import com.example.fittrack.data.mapper.toEntity
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.repository.EjercicioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EjercicioRepositoryImpl(
    private val dao: EjercicioDao
) : EjercicioRepository {

    override fun getEjercicios(): Flow<List<Ejercicio>> {
        return dao.getEjercicios().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getEjercicioById(id: String): Flow<Ejercicio?> {
        return dao.getEjercicioById(id).map { it?.toDomain() }
    }

    override suspend fun insertEjercicio(ejercicio: Ejercicio) {
        dao.insertEjercicio(ejercicio.toEntity())
    }

    override suspend fun updateEjercicio(ejercicio: Ejercicio) {
        dao.updateEjercicio(ejercicio.toEntity())
    }

    override suspend fun deleteEjercicio(id: String) {
        dao.deleteEjercicio(id)
    }
}
