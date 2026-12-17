package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coach_mensajes")
data class CoachMensajeEntity(
    @PrimaryKey val id: String,
    val conversacionId: String = "conv_principal",
    val esUsuario: Boolean,
    val texto: String,
    val fechaEpochMs: Long
)
