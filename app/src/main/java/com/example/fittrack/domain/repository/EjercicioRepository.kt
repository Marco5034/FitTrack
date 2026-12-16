package com.example.fittrack.domain.repository

import com.example.fittrack.domain.model.Ejercicio
import kotlinx.coroutines.flow.Flow

interface EjercicioRepository {
    fun getEjercicios(): Flow<List<Ejercicio>>
    fun getEjercicioById(id: String): Flow<Ejercicio?>
    suspend fun insertEjercicio(ejercicio: Ejercicio)
    suspend fun updateEjercicio(ejercicio: Ejercicio)
    suspend fun deleteEjercicio(id: String)
}
