package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fittrack.data.local.database.entity.PlanificacionEntity
import com.example.fittrack.data.local.database.entity.SemanaPlanificacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanificacionDao {
    @Query("SELECT * FROM planificaciones ORDER BY fechaInicioEpochMs DESC")
    fun getPlanificaciones(): Flow<List<PlanificacionEntity>>

    @Query("SELECT * FROM planificaciones WHERE estado = 'ACTIVA' LIMIT 1")
    fun getPlanificacionActiva(): Flow<PlanificacionEntity?>

    @Query("SELECT * FROM semanas_planificacion WHERE planificacionId = :planificacionId ORDER BY numeroSemana ASC")
    fun getSemanasForPlanificacion(planificacionId: String): Flow<List<SemanaPlanificacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanificacion(planificacion: PlanificacionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemanas(semanas: List<SemanaPlanificacionEntity>)

    @Update
    suspend fun updatePlanificacion(planificacion: PlanificacionEntity)
}
