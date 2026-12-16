package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fittrack.data.local.database.entity.RegistroPesoCorporalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PesoCorporalDao {
    @Query("SELECT * FROM registros_peso_corporal ORDER BY fechaHoraEpochMs DESC")
    fun getHistorialPeso(): Flow<List<RegistroPesoCorporalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistroPeso(registro: RegistroPesoCorporalEntity)

    @Query("DELETE FROM registros_peso_corporal WHERE id = :id")
    suspend fun deleteRegistroPeso(id: String)
}
