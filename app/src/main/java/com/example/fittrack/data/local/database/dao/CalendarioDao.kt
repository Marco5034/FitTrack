package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fittrack.data.local.database.entity.CalendarioDiaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarioDao {
    @Query("SELECT * FROM calendario_semanal")
    fun getCalendarioSemanal(): Flow<List<CalendarioDiaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun asignarDia(dia: CalendarioDiaEntity)

    @Query("UPDATE calendario_semanal SET rutinaId = NULL, diaRutinaId = NULL, rutinaNombre = NULL, diaNombre = NULL WHERE diaSemana = :diaSemana")
    suspend fun limpiarDia(diaSemana: String)
}
