package com.example.fittrack.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.GrupoMuscular

@Entity(tableName = "ejercicios")
data class EjercicioEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val grupoMuscularPrincipal: GrupoMuscular,
    val gruposMuscularesSecundarios: List<GrupoMuscular>,
    val equipamiento: Equipamiento,
    val descripcion: String,
    val esPersonalizado: Boolean
)
