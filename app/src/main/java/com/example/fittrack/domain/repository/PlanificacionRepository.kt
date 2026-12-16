package com.example.fittrack.domain.repository

import com.example.fittrack.domain.model.Planificacion
import kotlinx.coroutines.flow.Flow

interface PlanificacionRepository {
    fun getPlanificaciones(): Flow<List<Planificacion>>
    fun getPlanificacionActiva(): Flow<Planificacion?>
    suspend fun insertPlanificacion(planificacion: Planificacion)
    suspend fun updatePlanificacion(planificacion: Planificacion)
}
