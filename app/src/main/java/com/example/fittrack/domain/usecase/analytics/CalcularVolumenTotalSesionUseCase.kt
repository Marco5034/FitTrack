package com.example.fittrack.domain.usecase.analytics

import com.example.fittrack.domain.model.SesionEntrenamiento

class CalcularVolumenTotalSesionUseCase {
    operator fun invoke(sesion: SesionEntrenamiento): Double {
        return sesion.series
            .filter { it.completada && it.tipoSerie.cuentaParaVolumenEfectivo }
            .sumOf { it.pesoUtilizadoLbs * it.repeticionesRealizadas }
    }
}
