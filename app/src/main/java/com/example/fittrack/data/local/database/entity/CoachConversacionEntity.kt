package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coach_conversaciones")
data class CoachConversacionEntity(
    @PrimaryKey val id: String,
    val titulo: String,
    val ultimoMensaje: String,
    val fechaActualizacionEpochMs: Long
)
