package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fittrack.data.local.database.entity.SerieRegistroEntity
import com.example.fittrack.data.local.database.entity.SesionEntity
import com.example.fittrack.domain.model.EstadoSesion
import kotlinx.coroutines.flow.Flow

@Dao
interface SesionDao {
    @Query("SELECT * FROM sesiones WHERE estado = 'EN_PROCESO' ORDER BY fechaInicioEpochMs DESC LIMIT 1")
    fun getSesionActiva(): Flow<SesionEntity?>

    @Query("SELECT * FROM sesiones ORDER BY fechaInicioEpochMs DESC")
    fun getHistorialSesiones(): Flow<List<SesionEntity>>

    @Query("SELECT * FROM sesiones WHERE id = :id LIMIT 1")
    fun getSesionById(id: String): Flow<SesionEntity?>

    @Query("SELECT * FROM series_registro WHERE sesionId = :sesionId ORDER BY numeroSerie ASC")
    fun getSeriesForSesion(sesionId: String): Flow<List<SerieRegistroEntity>>

    @Query("SELECT * FROM series_registro ORDER BY numeroSerie ASC")
    fun getAllSeries(): Flow<List<SerieRegistroEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSesion(sesion: SesionEntity)

    @Update
    suspend fun updateSesion(sesion: SesionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSerie(serie: SerieRegistroEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(series: List<SerieRegistroEntity>)

    @Query("DELETE FROM series_registro WHERE id = :serieId AND sesionId = :sesionId")
    suspend fun deleteSerie(sesionId: String, serieId: String)

    @Query("UPDATE sesiones SET estado = 'FINALIZADA', fechaFinEpochMs = :fechaFinEpochMs WHERE id = :sesionId")
    suspend fun finalizarSesion(sesionId: String, fechaFinEpochMs: Long)

    @Query("UPDATE sesiones SET estado = 'CANCELADA' WHERE id = :sesionId")
    suspend fun cancelarSesion(sesionId: String)
}
