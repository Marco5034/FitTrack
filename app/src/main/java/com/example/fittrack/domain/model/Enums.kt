package com.example.fittrack.domain.model

enum class GrupoMuscular {
    PECHO,
    ESPALDA,
    HOMBROS,
    BICEPS,
    TRICEPS,
    CUADRICEPS,
    ISQUIOS,
    GEMELOS,
    GLUTEOS,
    ABDOMEN,
    ANTEBRAZO,
    CUERPO_COMPLETO,
    OTRO
}

enum class Equipamiento {
    BARRA,
    MANCUERNA,
    POLEA,
    MAQUINA,
    PESO_CORPORAL,
    KETTLEBELL,
    BANDA_RESISTENCIA,
    OTRO
}

enum class TipoSerie(
    val titulo: String,
    val descripcion: String,
    val cuentaParaVolumenEfectivo: Boolean
) {
    CALENTAMIENTO(
        titulo = "Serie de Calentamiento",
        descripcion = "Series previas con peso liviano para irrigar sangre al músculo, preparar articulaciones y activar el sistema nervioso. No generan fatiga excesiva ni cuentan para el volumen pesado.",
        cuentaParaVolumenEfectivo = false
    ),
    EFECTIVA(
        titulo = "Serie Efectiva (Trabajo)",
        descripcion = "Las series principales del entrenamiento realizadas con la carga objetivo manteniendo un esfuerzo alto (RPE 7-9). Son las responsables del estímulo de fuerza e hipertrofia.",
        cuentaParaVolumenEfectivo = true
    ),
    DROP_SET(
        titulo = "Drop Set (Serie Descendente)",
        descripcion = "Inmediatamente después de completar una serie efectiva, se reduce el peso un 20-30% sin descansar y se continúa hasta el agotamiento muscular.",
        cuentaParaVolumenEfectivo = true
    ),
    FALLO(
        titulo = "Serie al Fallo Muscular (RPE 10)",
        descripcion = "Serie llevada al límite absoluto donde es imposible realizar una repetición adicional con buena técnica. Requiere registrar exactamente las repeticiones reales logradas y el peso usado para medir tu límite máximo.",
        cuentaParaVolumenEfectivo = true
    )
}

enum class TipoProgresion(
    val titulo: String,
    val explicacion: String
) {
    LINEAL_PESO(
        titulo = "Incremento Lineal de Peso",
        explicacion = "Si completas las repeticiones objetivo esta semana, el sistema le suma automáticamente una cantidad fija de peso (ej. +5 lbs o +2.5 lbs) para la siguiente semana. Es la más efectiva para principiantes e intermedios."
    ),
    INCREMENTO_REPS(
        titulo = "Doble Progresión (Por Repeticiones)",
        explicacion = "Mantienes el mismo peso cada semana pero intentas hacer más repeticiones (ej. de 8 a 12 reps). Cuando logras el tope de repeticiones (12), el sistema sube el peso y reinicia las reps al mínimo (8)."
    ),
    PORCENTUAL(
        titulo = "Progresión por Porcentaje de 1RM",
        explicacion = "El peso de cada semana se calcula como un % de tu repetición máxima estimada (1RM). Ejemplo: Semana 1 al 70% 1RM, Semana 2 al 75% 1RM, Semana 3 al 80% 1RM."
    ),
    MANUAL(
        titulo = "Progresión Manual / Autorregulada",
        explicacion = "El sistema no cambia los pesos automáticamente. Tú decides en cada entrenamiento cuánto peso o repeticiones ajustar según tu sensación de esfuerzo."
    )
}

enum class EstadoSesion {
    EN_PROCESO,
    FINALIZADA,
    CANCELADA
}

enum class EstadoPlanificacion {
    PLANIFICADA,
    ACTIVA,
    COMPLETADA,
    ARCHIVADA
}

enum class EstadoDescanso {
    DETENIDO,
    CORRIENDO,
    PAUSADO,
    FINALIZADO
}
