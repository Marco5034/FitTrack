package com.example.fittrack.data.mapper

import com.example.fittrack.data.local.database.entity.DiaRutinaEntity
import com.example.fittrack.data.local.database.entity.EjercicioRutinaCrossRef
import com.example.fittrack.data.local.database.entity.RutinaEntity
import com.example.fittrack.domain.model.DiaRutina
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.EjercicioRutina
import com.example.fittrack.domain.model.Rutina

fun RutinaEntity.toDomain(
    diasMap: Map<DiaRutinaEntity, List<Pair<EjercicioRutinaCrossRef, Ejercicio>>>
): Rutina {
    val diasDominio = diasMap.map { (diaEntity, ejerciciosPairs) ->
        DiaRutina(
            id = diaEntity.id,
            nombre = diaEntity.nombre,
            orden = diaEntity.orden,
            ejercicios = ejerciciosPairs.map { (crossRef, ejercicio) ->
                EjercicioRutina(
                    id = crossRef.id,
                    ejercicio = ejercicio,
                    orden = crossRef.orden,
                    seriesObjetivo = crossRef.seriesObjetivo,
                    repsMinimasObjetivo = crossRef.repsMinimasObjetivo,
                    repsMaximasObjetivo = crossRef.repsMaximasObjetivo,
                    descansoObjetivoSegundos = crossRef.descansoObjetivoSegundos,
                    notas = crossRef.notas
                )
            }.sortedBy { it.orden }
        )
    }.sortedBy { it.orden }

    return Rutina(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        dias = diasDominio,
        fechaCreacionEpochMs = fechaCreacionEpochMs
    )
}

fun Rutina.toEntity(): RutinaEntity = RutinaEntity(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    fechaCreacionEpochMs = fechaCreacionEpochMs
)
