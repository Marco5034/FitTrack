package com.example.fittrack.domain.repository

import com.example.fittrack.domain.model.Rutina
import kotlinx.coroutines.flow.Flow

interface RutinaRepository {
    fun getRutinas(): Flow<List<Rutina>>
    fun getRutinaById(id: String): Flow<Rutina?>
    suspend fun insertRutina(rutina: Rutina)
    suspend fun updateRutina(rutina: Rutina)
    suspend fun deleteRutina(id: String)
}
