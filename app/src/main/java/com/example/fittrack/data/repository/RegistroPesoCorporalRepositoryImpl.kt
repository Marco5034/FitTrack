package com.example.fittrack.data.repository

import com.example.fittrack.data.local.database.dao.PesoCorporalDao
import com.example.fittrack.data.mapper.toDomain
import com.example.fittrack.data.mapper.toEntity
import com.example.fittrack.domain.model.RegistroPesoCorporal
import com.example.fittrack.domain.repository.RegistroPesoCorporalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RegistroPesoCorporalRepositoryImpl(
    private val dao: PesoCorporalDao
) : RegistroPesoCorporalRepository {

    override fun getHistorialPeso(): Flow<List<RegistroPesoCorporal>> {
        return dao.getHistorialPeso().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun registrarPeso(registro: RegistroPesoCorporal) {
        dao.insertRegistroPeso(registro.toEntity())
    }

    override suspend fun eliminarRegistroPeso(id: String) {
        dao.deleteRegistroPeso(id)
    }
}
