package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fittrack.data.local.database.entity.EjercicioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EjercicioDao {
    @Query("SELECT * FROM ejercicios ORDER BY nombre ASC")
    fun getEjercicios(): Flow<List<EjercicioEntity>>

    @Query("SELECT * FROM ejercicios WHERE id = :id LIMIT 1")
    fun getEjercicioById(id: String): Flow<EjercicioEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEjercicio(ejercicio: EjercicioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEjercicios(ejercicios: List<EjercicioEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEjerciciosIfAbsent(ejercicios: List<EjercicioEntity>)

    @Query("SELECT COUNT(*) FROM ejercicios")
    suspend fun countEjercicios(): Int

    @Update
    suspend fun updateEjercicio(ejercicio: EjercicioEntity)

    @Query("DELETE FROM ejercicios WHERE id = :id")
    suspend fun deleteEjercicio(id: String)
}
