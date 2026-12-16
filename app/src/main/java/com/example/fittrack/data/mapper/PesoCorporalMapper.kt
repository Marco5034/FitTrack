package com.example.fittrack.data.mapper

import com.example.fittrack.data.local.database.entity.RegistroPesoCorporalEntity
import com.example.fittrack.domain.model.RegistroPesoCorporal

fun RegistroPesoCorporalEntity.toDomain(): RegistroPesoCorporal = RegistroPesoCorporal(
    id = id,
    fechaHoraEpochMs = fechaHoraEpochMs,
    pesoLbs = pesoLbs,
    notas = notas
)

fun RegistroPesoCorporal.toEntity(): RegistroPesoCorporalEntity = RegistroPesoCorporalEntity(
    id = id,
    fechaHoraEpochMs = fechaHoraEpochMs,
    pesoLbs = pesoLbs,
    notas = notas
)
