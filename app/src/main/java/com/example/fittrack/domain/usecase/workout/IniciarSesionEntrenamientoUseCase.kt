package com.example.fittrack.domain.usecase.workout

import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.model.SesionYaEnProcesoException
import com.example.fittrack.domain.model.TipoSerie
import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import kotlinx.coroutines.flow.first
import java.util.UUID

class IniciarSesionEntrenamientoUseCase(
    private val rutinaRepository: RutinaRepository,
    private val sesionRepository: SesionEntrenamientoRepository
) {
    suspend operator fun invoke(
        rutinaId: String,
        diaRutinaId: String
    ): SesionEntrenamiento {
        // Regla 1: Validar que no exista una sesión activa en estado EN_PROCESO
        val sesionActiva = sesionRepository.getSesionActiva().first()
        if (sesionActiva != null && sesionActiva.estado == EstadoSesion.EN_PROCESO) {
            throw SesionYaEnProcesoException("No puedes iniciar un nuevo entrenamiento mientras tienes la sesión '${sesionActiva.nombre}' en proceso.")
        }

        // Regla 2: Obtener la rutina y el día correspondientes
        val rutina = rutinaRepository.getRutinaById(rutinaId).first()
            ?: throw IllegalArgumentException("La rutina con ID '$rutinaId' no existe.")

        val diaRutina = rutina.dias.find { it.id == diaRutinaId }
            ?: throw IllegalArgumentException("El día de rutina con ID '$diaRutinaId' no pertenece a la rutina '${rutina.nombre}'.")

        // Regla 3: Preparar la lista inicial de series objetivo
        val seriesIniciales = mutableListOf<SerieRegistro>()
        diaRutina.ejercicios.forEach { ejercicioConfig ->
            for (i in 1..ejercicioConfig.seriesObjetivo) {
                seriesIniciales.add(
                    SerieRegistro(
                        id = UUID.randomUUID().toString(),
                        ejercicioId = ejercicioConfig.ejercicio.id,
                        numeroSerie = i,
                        pesoUtilizadoLbs = 0.0,
                        repeticionesRealizadas = ejercicioConfig.repsMinimasObjetivo,
                        completada = false,
                        tipoSerie = TipoSerie.EFECTIVA
                    )
                )
            }
        }

        val nuevaSesion = SesionEntrenamiento(
            id = UUID.randomUUID().toString(),
            rutinaOrigenId = rutinaId,
            diaRutinaOrigenId = diaRutinaId,
            nombre = "${rutina.nombre} - ${diaRutina.nombre}",
            fechaInicioEpochMs = System.currentTimeMillis(),
            estado = EstadoSesion.EN_PROCESO,
            series = seriesIniciales
        )

        sesionRepository.guardarSesion(nuevaSesion)
        return nuevaSesion
    }
}
