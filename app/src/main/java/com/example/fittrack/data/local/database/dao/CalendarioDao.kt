package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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

    @Query("UPDATE calendario_semanal SET rutinaNombre = :rutinaNombre WHERE rutinaId = :rutinaId")
    suspend fun actualizarNombreRutina(rutinaId: String, rutinaNombre: String)

    @Query("UPDATE calendario_semanal SET diaNombre = :diaNombre WHERE diaRutinaId = :diaRutinaId")
    suspend fun actualizarNombreDia(diaRutinaId: String, diaNombre: String)

    @Query("UPDATE calendario_semanal SET rutinaId = NULL, diaRutinaId = NULL, rutinaNombre = NULL, diaNombre = NULL WHERE rutinaId = :rutinaId")
    suspend fun limpiarDiasPorRutina(rutinaId: String)

    @Query("SELECT * FROM calendario_semanal WHERE diaSemana = :diaSemana LIMIT 1")
    suspend fun getDiaSync(diaSemana: String): CalendarioDiaEntity?

    @Transaction
    suspend fun intercambiarDias(diaOrigen: String, diaDestino: String) {
        val origen = getDiaSync(diaOrigen)
        val destino = getDiaSync(diaDestino)

        asignarDia(
            CalendarioDiaEntity(
                diaSemana = diaOrigen,
                rutinaId = destino?.rutinaId,
                diaRutinaId = destino?.diaRutinaId,
                rutinaNombre = destino?.rutinaNombre,
                diaNombre = destino?.diaNombre
            )
        )
        asignarDia(
            CalendarioDiaEntity(
                diaSemana = diaDestino,
                rutinaId = origen?.rutinaId,
                diaRutinaId = origen?.diaRutinaId,
                rutinaNombre = origen?.rutinaNombre,
                diaNombre = origen?.diaNombre
            )
        )
    }
}
