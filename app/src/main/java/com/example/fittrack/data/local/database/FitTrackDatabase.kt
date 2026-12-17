package com.example.fittrack.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fittrack.data.local.database.dao.CalendarioDao
import com.example.fittrack.data.local.database.dao.CoachMensajeDao
import com.example.fittrack.data.local.database.dao.EjercicioDao
import com.example.fittrack.data.local.database.dao.PesoCorporalDao
import com.example.fittrack.data.local.database.dao.PlanificacionDao
import com.example.fittrack.data.local.database.dao.RutinaDao
import com.example.fittrack.data.local.database.dao.SesionDao
import com.example.fittrack.data.local.database.entity.CalendarioDiaEntity
import com.example.fittrack.data.local.database.entity.CoachConversacionEntity
import com.example.fittrack.data.local.database.entity.CoachMensajeEntity
import com.example.fittrack.data.local.database.entity.DiaRutinaEntity
import com.example.fittrack.data.local.database.entity.EjercicioEntity
import com.example.fittrack.data.local.database.entity.EjercicioRutinaCrossRef
import com.example.fittrack.data.local.database.entity.PlanificacionEntity
import com.example.fittrack.data.local.database.entity.RegistroPesoCorporalEntity
import com.example.fittrack.data.local.database.entity.RutinaEntity
import com.example.fittrack.data.local.database.entity.SemanaPlanificacionEntity
import com.example.fittrack.data.local.database.entity.SerieRegistroEntity
import com.example.fittrack.data.local.database.entity.SesionEntity
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.GrupoMuscular
import javax.inject.Provider

@Database(
    entities = [
        EjercicioEntity::class,
        RutinaEntity::class,
        DiaRutinaEntity::class,
        EjercicioRutinaCrossRef::class,
        SesionEntity::class,
        SerieRegistroEntity::class,
        RegistroPesoCorporalEntity::class,
        PlanificacionEntity::class,
        SemanaPlanificacionEntity::class,
        CalendarioDiaEntity::class,
        CoachMensajeEntity::class,
        CoachConversacionEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(FitTrackConverters::class)
abstract class FitTrackDatabase : RoomDatabase() {

    abstract fun ejercicioDao(): EjercicioDao
    abstract fun rutinaDao(): RutinaDao
    abstract fun sesionDao(): SesionDao
    abstract fun planificacionDao(): PlanificacionDao
    abstract fun pesoCorporalDao(): PesoCorporalDao
    abstract fun calendarioDao(): CalendarioDao
    abstract fun coachMensajeDao(): CoachMensajeDao

    companion object {
        fun getInitialExercises(): List<EjercicioEntity> {
            return listOf(
                EjercicioEntity(
                    id = "ej_press_banca",
                    nombre = "Press de Banca Plano",
                    grupoMuscularPrincipal = GrupoMuscular.PECHO,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.TRICEPS, GrupoMuscular.HOMBROS),
                    equipamiento = Equipamiento.BARRA,
                    descripcion = "Ejercicio básico compuesto para desarrollo pectoral.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_press_inclinado_mancuerna",
                    nombre = "Press Inclinado con Mancuernas",
                    grupoMuscularPrincipal = GrupoMuscular.PECHO,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.HOMBROS, GrupoMuscular.TRICEPS),
                    equipamiento = Equipamiento.MANCUERNA,
                    descripcion = "Enfoque en la porción clavicular del pectoral.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_dominadas",
                    nombre = "Dominadas",
                    grupoMuscularPrincipal = GrupoMuscular.ESPALDA,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.BICEPS),
                    equipamiento = Equipamiento.PESO_CORPORAL,
                    descripcion = "Ejercicio de tracción vertical para amplitud de espalda.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_remo_barra",
                    nombre = "Remo con Barra",
                    grupoMuscularPrincipal = GrupoMuscular.ESPALDA,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.BICEPS),
                    equipamiento = Equipamiento.BARRA,
                    descripcion = "Tracción horizontal para grosor de espalda.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_press_militar",
                    nombre = "Press Militar OHP",
                    grupoMuscularPrincipal = GrupoMuscular.HOMBROS,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.TRICEPS),
                    equipamiento = Equipamiento.BARRA,
                    descripcion = "Empuje vertical para deltoides anterior y triceps.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_elevaciones_laterales",
                    nombre = "Elevaciones Laterales",
                    grupoMuscularPrincipal = GrupoMuscular.HOMBROS,
                    gruposMuscularesSecundarios = emptyList(),
                    equipamiento = Equipamiento.MANCUERNA,
                    descripcion = "Aislamiento para la cabeza lateral del deltoides.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_sentadilla_barra",
                    nombre = "Sentadilla Trasera con Barra",
                    grupoMuscularPrincipal = GrupoMuscular.CUADRICEPS,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.GLUTEOS),
                    equipamiento = Equipamiento.BARRA,
                    descripcion = "Ejercicio rey para desarrollo de piernas.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_peso_muerto_rumano",
                    nombre = "Peso Muerto Rumano",
                    grupoMuscularPrincipal = GrupoMuscular.ISQUIOS,
                    gruposMuscularesSecundarios = listOf(GrupoMuscular.GLUTEOS),
                    equipamiento = Equipamiento.BARRA,
                    descripcion = "Enfoque en la cadena posterior e isquiotibiales.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_curl_biceps_barra",
                    nombre = "Curl de Biceps con Barra",
                    grupoMuscularPrincipal = GrupoMuscular.BICEPS,
                    gruposMuscularesSecundarios = emptyList(),
                    equipamiento = Equipamiento.BARRA,
                    descripcion = "Ejercicio clásico de flexión de codo para bíceps.",
                    esPersonalizado = false
                ),
                EjercicioEntity(
                    id = "ej_triceps_polea",
                    nombre = "Extensión de Tríceps en Polea",
                    grupoMuscularPrincipal = GrupoMuscular.TRICEPS,
                    gruposMuscularesSecundarios = emptyList(),
                    equipamiento = Equipamiento.POLEA,
                    descripcion = "Aislamiento de tríceps con cuerda o barra recta.",
                    esPersonalizado = false
                )
            )
        }
    }
}
