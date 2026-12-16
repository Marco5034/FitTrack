package com.example.fittrack.data.mapper

import com.example.fittrack.data.local.database.entity.PlanificacionEntity
import com.example.fittrack.data.local.database.entity.SemanaPlanificacionEntity
import com.example.fittrack.domain.model.Planificacion
import com.example.fittrack.domain.model.ProgresionCarga
import com.example.fittrack.domain.model.SemanaPlanificacion

fun PlanificacionEntity.toDomain(semanasEntities: List<SemanaPlanificacionEntity>): Planificacion {
    return Planificacion(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        rutinaBaseId = rutinaBaseId,
        duracionSemanas = duracionSemanas,
        semanas = semanasEntities.map { entity ->
            SemanaPlanificacion(
                id = entity.id,
                numeroSemana = entity.numeroSemana,
                diasProgramados = emptyList(),
                progresionAplicada = entity.tipoProgresion?.let { tipo ->
                    ProgresionCarga(
                        id = entity.id,
                        tipoProgresion = tipo,
                        incrementoPesoLbs = entity.incrementoPesoLbs,
                        incrementoReps = entity.incrementoReps,
                        porcentajeIncremento = entity.porcentajeIncremento
                    )
                }
            )
        }.sortedBy { it.numeroSemana },
        fechaInicioEpochMs = fechaInicioEpochMs,
        estado = estado
    )
}

fun Planificacion.toEntity(): PlanificacionEntity {
    return PlanificacionEntity(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        rutinaBaseId = rutinaBaseId,
        duracionSemanas = duracionSemanas,
        fechaInicioEpochMs = fechaInicioEpochMs,
        estado = estado
    )
}
