package com.example.fittrack.data.repository

import com.example.fittrack.data.local.database.dao.SesionDao
import com.example.fittrack.data.mapper.toDomain
import com.example.fittrack.data.mapper.toEntity
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class SesionEntrenamientoRepositoryImpl(
    private val sesionDao: SesionDao
) : SesionEntrenamientoRepository {

    override fun getSesionActiva(): Flow<SesionEntrenamiento?> {
        return sesionDao.getSesionActiva().flatMapLatest { sesionEntity ->
            if (sesionEntity == null) return@flatMapLatest flowOf(null)
            sesionDao.getSeriesForSesion(sesionEntity.id).map { seriesEntities ->
                sesionEntity.toDomain(seriesEntities)
            }
        }
    }

    override fun getHistorialSesiones(): Flow<List<SesionEntrenamiento>> {
        return combine(
            sesionDao.getHistorialSesiones(),
            sesionDao.getAllSeries()
        ) { sesionesEntities, allSeries ->
            if (sesionesEntities.isEmpty()) return@combine emptyList()
            val seriesPorSesion = allSeries.groupBy { it.sesionId }
            sesionesEntities.map { sesionEntity ->
                sesionEntity.toDomain(seriesPorSesion[sesionEntity.id].orEmpty())
            }
        }
            .flowOn(Dispatchers.Default)
            .distinctUntilChanged()
    }

    override fun getSesionById(id: String): Flow<SesionEntrenamiento?> {
        return sesionDao.getSesionById(id).flatMapLatest { sesionEntity ->
            if (sesionEntity == null) return@flatMapLatest flowOf(null)
            sesionDao.getSeriesForSesion(id).map { seriesEntities ->
                sesionEntity.toDomain(seriesEntities)
            }
        }
    }

    override suspend fun guardarSesion(sesion: SesionEntrenamiento) {
        sesionDao.insertSesion(sesion.toEntity())
        val seriesEntities = sesion.series.map { it.toEntity(sesion.id) }
        sesionDao.insertSeries(seriesEntities)
    }

    override suspend fun agregarOActualizarSerie(sesionId: String, serie: SerieRegistro) {
        sesionDao.insertSerie(serie.toEntity(sesionId))
    }

    override suspend fun eliminarSerie(sesionId: String, serieId: String) {
        sesionDao.deleteSerie(sesionId, serieId)
    }

    override suspend fun finalizarSesion(sesionId: String, fechaFinEpochMs: Long) {
        sesionDao.finalizarSesion(sesionId, fechaFinEpochMs)
    }

    override suspend fun cancelarSesion(sesionId: String) {
        sesionDao.cancelarSesion(sesionId)
    }
}
