package com.example.fittrack.domain.usecase.workout

import com.example.fittrack.domain.repository.SesionEntrenamientoRepository

class FinalizarSesionUseCase(
    private val sesionRepository: SesionEntrenamientoRepository
) {
    suspend operator fun invoke(
        sesionId: String,
        fechaFinEpochMs: Long = System.currentTimeMillis()
    ) {
        sesionRepository.finalizarSesion(sesionId, fechaFinEpochMs)
    }
}
