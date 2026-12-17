package com.example.fittrack.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.fittrack.data.local.database.entity.CoachConversacionEntity
import com.example.fittrack.data.local.database.entity.CoachMensajeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoachMensajeDao {
    @Query("SELECT * FROM coach_conversaciones ORDER BY fechaActualizacionEpochMs DESC")
    fun getConversaciones(): Flow<List<CoachConversacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversacion(conversacion: CoachConversacionEntity)

    @Query("DELETE FROM coach_mensajes WHERE conversacionId = :conversacionId")
    suspend fun deleteMensajesPorConversacion(conversacionId: String)

    @Query("DELETE FROM coach_conversaciones WHERE id = :conversacionId")
    suspend fun deleteConversacionById(conversacionId: String)

    @Transaction
    suspend fun deleteConversacionCompleta(conversacionId: String) {
        deleteMensajesPorConversacion(conversacionId)
        deleteConversacionById(conversacionId)
    }

    @Query("SELECT * FROM coach_mensajes WHERE conversacionId = :conversacionId ORDER BY fechaEpochMs ASC")
    fun getMensajesPorConversacion(conversacionId: String): Flow<List<CoachMensajeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMensaje(mensaje: CoachMensajeEntity)

    @Query("DELETE FROM coach_mensajes")
    suspend fun limpiarMensajes()
}
