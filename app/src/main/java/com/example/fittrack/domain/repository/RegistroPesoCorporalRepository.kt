package com.example.fittrack.domain.repository

import com.example.fittrack.domain.model.RegistroPesoCorporal
import kotlinx.coroutines.flow.Flow

interface RegistroPesoCorporalRepository {
    fun getHistorialPeso(): Flow<List<RegistroPesoCorporal>>
    suspend fun registrarPeso(registro: RegistroPesoCorporal)
    suspend fun eliminarRegistroPeso(id: String)
}
