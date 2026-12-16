package com.example.fittrack.domain.usecase.workout

import com.example.fittrack.domain.model.SerieRegistro
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository

class RegistrarSerieUseCase(
    private val sesionRepository: SesionEntrenamientoRepository
) {
    suspend operator fun invoke(
        sesionId: String,
        serie: SerieRegistro
    ) {
        require(serie.pesoUtilizadoLbs >= 0.0) { "El peso utilizado debe ser mayor o igual a 0 lbs" }
        require(serie.repeticionesRealizadas >= 0) { "Las repeticiones deben ser un número positivo o cero" }
        serie.rpe?.let { rpe ->
            require(rpe in 1.0f..10.0f) { "El RPE debe estar entre 1.0 y 10.0" }
        }

        sesionRepository.agregarOActualizarSerie(sesionId, serie)
    }
}
