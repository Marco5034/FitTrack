package com.example.fittrack.domain.usecase.analytics

import kotlin.math.roundToInt

class Calcular1RMEstimadoUseCase {
    operator fun invoke(pesoLbs: Double, repeticiones: Int): Double {
        if (pesoLbs <= 0.0 || repeticiones <= 0) return 0.0
        if (repeticiones == 1) return pesoLbs

        // Fórmula Epley: 1RM = Peso * (1 + Reps / 30)
        val epley1RM = pesoLbs * (1.0 + (repeticiones / 30.0))
        return (epley1RM * 10.0).roundToInt() / 10.0
    }
}
