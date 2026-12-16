package com.example.fittrack.data.local.database

import androidx.room.TypeConverter
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.EstadoPlanificacion
import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.GrupoMuscular
import com.example.fittrack.domain.model.TipoProgresion
import com.example.fittrack.domain.model.TipoSerie

class FitTrackConverters {

    @TypeConverter
    fun fromGrupoMuscularList(value: List<GrupoMuscular>): String {
        return value.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toGrupoMuscularList(value: String): List<GrupoMuscular> {
        if (value.isBlank()) return emptyList()
        return value.split(",").mapNotNull {
            runCatching { GrupoMuscular.valueOf(it) }.getOrNull()
        }
    }

    @TypeConverter
    fun fromGrupoMuscular(value: GrupoMuscular): String = value.name

    @TypeConverter
    fun toGrupoMuscular(value: String): GrupoMuscular = GrupoMuscular.valueOf(value)

    @TypeConverter
    fun fromEquipamiento(value: Equipamiento): String = value.name

    @TypeConverter
    fun toEquipamiento(value: String): Equipamiento = Equipamiento.valueOf(value)

    @TypeConverter
    fun fromTipoSerie(value: TipoSerie): String = value.name

    @TypeConverter
    fun toTipoSerie(value: String): TipoSerie = TipoSerie.valueOf(value)

    @TypeConverter
    fun fromEstadoSesion(value: EstadoSesion): String = value.name

    @TypeConverter
    fun toEstadoSesion(value: String): EstadoSesion = EstadoSesion.valueOf(value)

    @TypeConverter
    fun fromEstadoPlanificacion(value: EstadoPlanificacion): String = value.name

    @TypeConverter
    fun toEstadoPlanificacion(value: String): EstadoPlanificacion = EstadoPlanificacion.valueOf(value)

    @TypeConverter
    fun fromTipoProgresion(value: TipoProgresion?): String = value?.name ?: ""

    @TypeConverter
    fun toTipoProgresion(value: String): TipoProgresion? {
        if (value.isBlank()) return null
        return runCatching { TipoProgresion.valueOf(value) }.getOrNull()
    }
}
