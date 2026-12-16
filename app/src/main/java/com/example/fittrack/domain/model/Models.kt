package com.example.fittrack.domain.model

data class Ejercicio(
    val id: String,
    val nombre: String,
    val grupoMuscularPrincipal: GrupoMuscular,
    val gruposMuscularesSecundarios: List<GrupoMuscular> = emptyList(),
    val equipamiento: Equipamiento,
    val descripcion: String = "",
    val esPersonalizado: Boolean = false
)

data class EjercicioRutina(
    val id: String,
    val ejercicio: Ejercicio,
    val orden: Int,
    val seriesObjetivo: Int,
    val repsMinimasObjetivo: Int,
    val repsMaximasObjetivo: Int,
    val descansoObjetivoSegundos: Int,
    val notas: String = ""
)

data class DiaRutina(
    val id: String,
    val nombre: String,
    val orden: Int,
    val ejercicios: List<EjercicioRutina> = emptyList()
)

data class Rutina(
    val id: String,
    val nombre: String,
    val descripcion: String = "",
    val dias: List<DiaRutina> = emptyList(),
    val fechaCreacionEpochMs: Long = System.currentTimeMillis()
)

data class ProgresionCarga(
    val id: String,
    val tipoProgresion: TipoProgresion,
    val incrementoPesoLbs: Double = 0.0,
    val incrementoReps: Int = 0,
    val porcentajeIncremento: Double = 0.0
)

data class SemanaPlanificacion(
    val id: String,
    val numeroSemana: Int,
    val diasProgramados: List<DiaRutina>,
    val progresionAplicada: ProgresionCarga? = null
)

data class Planificacion(
    val id: String,
    val nombre: String,
    val descripcion: String = "",
    val rutinaBaseId: String,
    val duracionSemanas: Int,
    val semanas: List<SemanaPlanificacion> = emptyList(),
    val fechaInicioEpochMs: Long = System.currentTimeMillis(),
    val estado: EstadoPlanificacion = EstadoPlanificacion.PLANIFICADA
)

data class SerieRegistro(
    val id: String,
    val ejercicioId: String,
    val numeroSerie: Int,
    val pesoUtilizadoLbs: Double,
    val repeticionesRealizadas: Int,
    val rpe: Float? = null,
    val completada: Boolean = true,
    val tipoSerie: TipoSerie = TipoSerie.EFECTIVA,
    val tiempoDescansoRealSegundos: Int = 0
)

data class SesionEntrenamiento(
    val id: String,
    val rutinaOrigenId: String,
    val diaRutinaOrigenId: String,
    val nombre: String,
    val fechaInicioEpochMs: Long = System.currentTimeMillis(),
    val fechaFinEpochMs: Long? = null,
    val estado: EstadoSesion = EstadoSesion.EN_PROCESO,
    val series: List<SerieRegistro> = emptyList(),
    val notasGenerales: String = ""
)

data class Descanso(
    val duracionObjetivoSegundos: Int,
    val tiempoRestanteSegundos: Int,
    val estado: EstadoDescanso = EstadoDescanso.DETENIDO
)

data class RegistroPesoCorporal(
    val id: String,
    val fechaHoraEpochMs: Long = System.currentTimeMillis(),
    val pesoLbs: Double,
    val notas: String = ""
)

class SesionYaEnProcesoException(message: String = "Ya existe un entrenamiento activo en proceso") : Exception(message)
