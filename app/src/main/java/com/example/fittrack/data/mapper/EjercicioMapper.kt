package com.example.fittrack.data.mapper

import com.example.fittrack.data.local.database.entity.EjercicioEntity
import com.example.fittrack.domain.model.Ejercicio

fun EjercicioEntity.toDomain(): Ejercicio = Ejercicio(
    id = id,
    nombre = nombre,
    grupoMuscularPrincipal = grupoMuscularPrincipal,
    gruposMuscularesSecundarios = gruposMuscularesSecundarios,
    equipamiento = equipamiento,
    descripcion = descripcion,
    esPersonalizado = esPersonalizado
)

fun Ejercicio.toEntity(): EjercicioEntity = EjercicioEntity(
    id = id,
    nombre = nombre,
    grupoMuscularPrincipal = grupoMuscularPrincipal,
    gruposMuscularesSecundarios = gruposMuscularesSecundarios,
    equipamiento = equipamiento,
    descripcion = descripcion,
    esPersonalizado = esPersonalizado
)
