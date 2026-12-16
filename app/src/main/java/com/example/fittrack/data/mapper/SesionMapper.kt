package com.example.fittrack.data.mapper

import com.example.fittrack.data.local.database.entity.SerieRegistroEntity
import com.example.fittrack.data.local.database.entity.SesionEntity
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento

fun SesionEntity.toDomain(series: List<SerieRegistroEntity>): SesionEntrenamiento {
    return SesionEntrenamiento(
        id = id,
        rutinaOrigenId = rutinaOrigenId,
        diaRutinaOrigenId = diaRutinaOrigenId,
        nombre = nombre,
        fechaInicioEpochMs = fechaInicioEpochMs,
        fechaFinEpochMs = fechaFinEpochMs,
        estado = estado,
        series = series.map { it.toDomain() }.sortedBy { it.numeroSerie },
        notasGenerales = notasGenerales
    )
}

fun SerieRegistroEntity.toDomain(): SerieRegistro {
    return SerieRegistro(
        id = id,
        ejercicioId = ejercicioId,
        numeroSerie = numeroSerie,
        pesoUtilizadoLbs = pesoUtilizadoLbs,
        repeticionesRealizadas = repeticionesRealizadas,
        rpe = rpe,
        completada = completada,
        tipoSerie = tipoSerie,
        tiempoDescansoRealSegundos = tiempoDescansoRealSegundos
    )
}

fun SesionEntrenamiento.toEntity(): SesionEntity {
    return SesionEntity(
        id = id,
        rutinaOrigenId = rutinaOrigenId,
        diaRutinaOrigenId = diaRutinaOrigenId,
        nombre = nombre,
        fechaInicioEpochMs = fechaInicioEpochMs,
        fechaFinEpochMs = fechaFinEpochMs,
        estado = estado,
        notasGenerales = notasGenerales
    )
}

fun SerieRegistro.toEntity(sesionId: String): SerieRegistroEntity {
    return SerieRegistroEntity(
        id = id,
        sesionId = sesionId,
        ejercicioId = ejercicioId,
        numeroSerie = numeroSerie,
        pesoUtilizadoLbs = pesoUtilizadoLbs,
        repeticionesRealizadas = repeticionesRealizadas,
        rpe = rpe,
        completada = completada,
        tipoSerie = tipoSerie,
        tiempoDescansoRealSegundos = tiempoDescansoRealSegundos
    )
}
