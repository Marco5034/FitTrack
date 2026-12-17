package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.fittrack.data.local.database.entity.DiaRutinaEntity
import com.example.fittrack.data.local.database.entity.EjercicioRutinaCrossRef
import com.example.fittrack.data.local.database.entity.RutinaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RutinaDao {
    @Query("SELECT * FROM rutinas ORDER BY fechaCreacionEpochMs DESC")
    fun getRutinas(): Flow<List<RutinaEntity>>

    @Query("SELECT * FROM rutinas WHERE id = :id LIMIT 1")
    fun getRutinaById(id: String): Flow<RutinaEntity?>

    @Query("SELECT * FROM dias_rutina WHERE rutinaId = :rutinaId ORDER BY orden ASC")
    fun getDiasForRutina(rutinaId: String): Flow<List<DiaRutinaEntity>>

    @Query("SELECT * FROM dias_rutina ORDER BY orden ASC")
    fun getAllDias(): Flow<List<DiaRutinaEntity>>

    @Query("SELECT * FROM ejercicios_rutina WHERE diaRutinaId = :diaRutinaId ORDER BY orden ASC")
    fun getEjerciciosForDia(diaRutinaId: String): Flow<List<EjercicioRutinaCrossRef>>

    @Query("SELECT * FROM ejercicios_rutina ORDER BY orden ASC")
    fun getAllEjerciciosRutina(): Flow<List<EjercicioRutinaCrossRef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRutina(rutina: RutinaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDias(dias: List<DiaRutinaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEjerciciosRutina(ejercicios: List<EjercicioRutinaCrossRef>)

    @Query("DELETE FROM dias_rutina WHERE rutinaId = :rutinaId")
    suspend fun deleteDiasForRutina(rutinaId: String)

    @Query("DELETE FROM ejercicios_rutina WHERE diaRutinaId IN (SELECT id FROM dias_rutina WHERE rutinaId = :rutinaId)")
    suspend fun deleteEjerciciosForRutina(rutinaId: String)

    @Query("DELETE FROM rutinas WHERE id = :id")
    suspend fun deleteRutina(id: String)

    @Transaction
    suspend fun insertRutinaCompleta(
        rutina: RutinaEntity,
        dias: List<DiaRutinaEntity>,
        crossRefs: List<EjercicioRutinaCrossRef>
    ) {
        deleteEjerciciosForRutina(rutina.id)
        deleteDiasForRutina(rutina.id)
        insertRutina(rutina)
        insertDias(dias)
        insertEjerciciosRutina(crossRefs)
    }

    @Transaction
    suspend fun deleteRutinaCompleta(id: String) {
        deleteEjerciciosForRutina(id)
        deleteDiasForRutina(id)
        deleteRutina(id)
    }
}
