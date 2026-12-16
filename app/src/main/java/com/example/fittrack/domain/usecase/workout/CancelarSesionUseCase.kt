package com.example.fittrack.domain.usecase.workout

import com.example.fittrack.domain.repository.SesionEntrenamientoRepository

class CancelarSesionUseCase(
    private val sesionRepository: SesionEntrenamientoRepository
) {
    suspend operator fun invoke(sesionId: String) {
        sesionRepository.cancelarSesion(sesionId)
    }
}
