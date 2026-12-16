package com.example.fittrack.domain.repository

import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento
import kotlinx.coroutines.flow.Flow

interface SesionEntrenamientoRepository {
    fun getSesionActiva(): Flow<SesionEntrenamiento?>
    fun getHistorialSesiones(): Flow<List<SesionEntrenamiento>>
    fun getSesionById(id: String): Flow<SesionEntrenamiento?>
    suspend fun guardarSesion(sesion: SesionEntrenamiento)
    suspend fun agregarOActualizarSerie(sesionId: String, serie: SerieRegistro)
    suspend fun eliminarSerie(sesionId: String, serieId: String)
    suspend fun finalizarSesion(sesionId: String, fechaFinEpochMs: Long)
    suspend fun cancelarSesion(sesionId: String)
}
