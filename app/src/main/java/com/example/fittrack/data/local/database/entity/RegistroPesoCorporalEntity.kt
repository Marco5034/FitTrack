package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fittrack.domain.model.EstadoPlanificacion
import com.example.fittrack.domain.model.TipoProgresion

@Entity(tableName = "registros_peso_corporal")
data class RegistroPesoCorporalEntity(
    @PrimaryKey val id: String,
    val fechaHoraEpochMs: Long,
    val pesoLbs: Double,
    val notas: String
)

@Entity(tableName = "planificaciones")
data class PlanificacionEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val descripcion: String,
    val rutinaBaseId: String,
    val duracionSemanas: Int,
    val fechaInicioEpochMs: Long,
    val estado: EstadoPlanificacion
)

@Entity(tableName = "semanas_planificacion")
data class SemanaPlanificacionEntity(
    @PrimaryKey val id: String,
    val planificacionId: String,
    val numeroSemana: Int,
    val tipoProgresion: TipoProgresion?,
    val incrementoPesoLbs: Double,
    val incrementoReps: Int,
    val porcentajeIncremento: Double
)
