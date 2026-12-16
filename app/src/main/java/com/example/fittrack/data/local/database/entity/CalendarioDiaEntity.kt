package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendario_semanal")
data class CalendarioDiaEntity(
    @PrimaryKey val diaSemana: String, // "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"
    val rutinaId: String?,
    val diaRutinaId: String?,
    val rutinaNombre: String?,
    val diaNombre: String?
)
