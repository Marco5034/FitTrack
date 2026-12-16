package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rutinas")
data class RutinaEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val descripcion: String,
    val fechaCreacionEpochMs: Long
)

@Entity(tableName = "dias_rutina")
data class DiaRutinaEntity(
    @PrimaryKey val id: String,
    val rutinaId: String,
    val nombre: String,
    val orden: Int
)

@Entity(tableName = "ejercicios_rutina")
data class EjercicioRutinaCrossRef(
    @PrimaryKey val id: String,
    val diaRutinaId: String,
    val ejercicioId: String,
    val orden: Int,
    val seriesObjetivo: Int,
    val repsMinimasObjetivo: Int,
    val repsMaximasObjetivo: Int,
    val descansoObjetivoSegundos: Int,
    val notas: String
)
