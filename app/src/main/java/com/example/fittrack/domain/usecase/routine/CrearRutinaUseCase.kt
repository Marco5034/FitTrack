package com.example.fittrack.domain.usecase.routine

import com.example.fittrack.domain.model.Rutina
import com.example.fittrack.domain.repository.RutinaRepository

class CrearRutinaUseCase(
    private val rutinaRepository: RutinaRepository
) {
    suspend operator fun invoke(rutina: Rutina) {
        require(rutina.nombre.isNotBlank()) { "El nombre de la rutina no puede estar vacío" }
        require(rutina.dias.isNotEmpty()) { "La rutina debe tener al menos un día configurado" }

        rutina.dias.forEachIndexed { index, dia ->
            require(dia.nombre.isNotBlank()) { "El nombre del día #${index + 1} no puede estar vacío" }
        }

        rutinaRepository.insertRutina(rutina)
    }
}
