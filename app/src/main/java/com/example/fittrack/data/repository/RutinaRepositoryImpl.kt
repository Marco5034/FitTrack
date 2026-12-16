package com.example.fittrack.data.repository

import com.example.fittrack.data.local.database.dao.EjercicioDao
import com.example.fittrack.data.local.database.dao.RutinaDao
import com.example.fittrack.data.local.database.entity.DiaRutinaEntity
import com.example.fittrack.data.local.database.entity.EjercicioRutinaCrossRef
import com.example.fittrack.data.mapper.toDomain
import com.example.fittrack.data.mapper.toEntity
import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.repository.RutinaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn

class RutinaRepositoryImpl(
    private val rutinaDao: RutinaDao,
    private val ejercicioDao: EjercicioDao
) : RutinaRepository {

    override fun getRutinas(): Flow<List<Rutina>> {
        return combine(
            rutinaDao.getRutinas(),
            rutinaDao.getAllDias(),
            rutinaDao.getAllEjerciciosRutina(),
            ejercicioDao.getEjercicios()
        ) { rutinas, allDias, allCrossRefs, ejercicios ->
            if (rutinas.isEmpty()) return@combine emptyList()

            val ejerciciosMap = ejercicios.associate { it.id to it.toDomain() }
            val crossRefsByDia = allCrossRefs.groupBy { it.diaRutinaId }
            val diasByRutina = allDias.groupBy { it.rutinaId }

            rutinas.map { rutinaEntity ->
                val dias = diasByRutina[rutinaEntity.id].orEmpty()
                val diasMap = dias.associateWith { dia ->
                    crossRefsByDia[dia.id].orEmpty().mapNotNull { crossRef ->
                        ejerciciosMap[crossRef.ejercicioId]?.let { ej -> crossRef to ej }
                    }
                }
                rutinaEntity.toDomain(diasMap)
            }
        }
            .flowOn(Dispatchers.Default)
            .distinctUntilChanged()
    }

    override fun getRutinaById(id: String): Flow<Rutina?> {
        return combine(
            rutinaDao.getRutinaById(id),
            rutinaDao.getDiasForRutina(id),
            rutinaDao.getAllEjerciciosRutina(),
            ejercicioDao.getEjercicios()
        ) { rutinaEntity, dias, allCrossRefs, ejercicios ->
            if (rutinaEntity == null) return@combine null
            val ejerciciosMap = ejercicios.associate { it.id to it.toDomain() }
            val crossRefsByDia = allCrossRefs.groupBy { it.diaRutinaId }
            val diasMap = dias.associateWith { dia ->
                crossRefsByDia[dia.id].orEmpty().mapNotNull { crossRef ->
                    ejerciciosMap[crossRef.ejercicioId]?.let { ej -> crossRef to ej }
                }
            }
            rutinaEntity.toDomain(diasMap)
        }
            .flowOn(Dispatchers.Default)
            .distinctUntilChanged()
    }

    override suspend fun insertRutina(rutina: Rutina) {
        val diasEntities = rutina.dias.map { dia ->
            DiaRutinaEntity(
                id = dia.id,
                rutinaId = rutina.id,
                nombre = dia.nombre,
                orden = dia.orden
            )
        }
        val crossRefs = rutina.dias.flatMap { dia ->
            dia.ejercicios.map { ejConfig ->
                EjercicioRutinaCrossRef(
                    id = ejConfig.id,
                    diaRutinaId = dia.id,
                    ejercicioId = ejConfig.ejercicio.id,
                    orden = ejConfig.orden,
                    seriesObjetivo = ejConfig.seriesObjetivo,
                    repsMinimasObjetivo = ejConfig.repsMinimasObjetivo,
                    repsMaximasObjetivo = ejConfig.repsMaximasObjetivo,
                    descansoObjetivoSegundos = ejConfig.descansoObjetivoSegundos,
                    notas = ejConfig.notas
                )
            }
        }
        rutinaDao.insertRutinaCompleta(rutina.toEntity(), diasEntities, crossRefs)
    }

    override suspend fun updateRutina(rutina: Rutina) {
        insertRutina(rutina)
    }

    override suspend fun deleteRutina(id: String) {
        rutinaDao.deleteRutinaCompleta(id)
    }
}
