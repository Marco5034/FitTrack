package com.example.fittrack.data.repository

import com.example.fittrack.data.local.database.dao.PlanificacionDao
import com.example.fittrack.data.local.database.entity.SemanaPlanificacionEntity
import com.example.fittrack.data.mapper.toDomain
import com.example.fittrack.data.mapper.toEntity
import com.example.fittrack.domain.model.Planificacion
import com.example.fittrack.domain.repository.PlanificacionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class PlanificacionRepositoryImpl(
    private val dao: PlanificacionDao
) : PlanificacionRepository {

    override fun getPlanificaciones(): Flow<List<Planificacion>> {
        return dao.getPlanificaciones().flatMapLatest { entities ->
            if (entities.isEmpty()) return@flatMapLatest flowOf(emptyList())

            val flows = entities.map { entity ->
                dao.getSemanasForPlanificacion(entity.id).map { semanasEntities ->
                    entity.toDomain(semanasEntities)
                }
            }
            combine(flows) { array -> array.toList() }
        }
    }

    override fun getPlanificacionActiva(): Flow<Planificacion?> {
        return dao.getPlanificacionActiva().flatMapLatest { entity ->
            if (entity == null) return@flatMapLatest flowOf(null)
            dao.getSemanasForPlanificacion(entity.id).map { semanasEntities ->
                entity.toDomain(semanasEntities)
            }
        }
    }

    override suspend fun insertPlanificacion(planificacion: Planificacion) {
        dao.insertPlanificacion(planificacion.toEntity())
        val semanasEntities = planificacion.semanas.map { semana ->
            SemanaPlanificacionEntity(
                id = semana.id,
                planificacionId = planificacion.id,
                numeroSemana = semana.numeroSemana,
                tipoProgresion = semana.progresionAplicada?.tipoProgresion,
                incrementoPesoLbs = semana.progresionAplicada?.incrementoPesoLbs ?: 0.0,
                incrementoReps = semana.progresionAplicada?.incrementoReps ?: 0,
                porcentajeIncremento = semana.progresionAplicada?.porcentajeIncremento ?: 0.0
            )
        }
        dao.insertSemanas(semanasEntities)
    }

    override suspend fun updatePlanificacion(planificacion: Planificacion) {
        insertPlanificacion(planificacion)
    }
}
