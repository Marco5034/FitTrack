package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.TipoSerie

@Entity(tableName = "sesiones")
data class SesionEntity(
    @PrimaryKey val id: String,
    val rutinaOrigenId: String,
    val diaRutinaOrigenId: String,
    val nombre: String,
    val fechaInicioEpochMs: Long,
    val fechaFinEpochMs: Long?,
    val estado: EstadoSesion,
    val notasGenerales: String
)

@Entity(tableName = "series_registro")
data class SerieRegistroEntity(
    @PrimaryKey val id: String,
    val sesionId: String,
    val ejercicioId: String,
    val numeroSerie: Int,
    val pesoUtilizadoLbs: Double,
    val repeticionesRealizadas: Int,
    val rpe: Float?,
    val completada: Boolean,
    val tipoSerie: TipoSerie,
    val tiempoDescansoRealSegundos: Int
)
