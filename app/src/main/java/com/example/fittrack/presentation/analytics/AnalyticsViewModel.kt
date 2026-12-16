package com.example.fittrack.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.domain.model.EstadoSesion
import com.example.fittrack.domain.model.RegistroPesoCorporal
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.repository.EjercicioRepository
import com.example.fittrack.domain.repository.RegistroPesoCorporalRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import com.example.fittrack.domain.usecase.analytics.CalcularVolumenTotalSesionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AnalyticsUiState(
    val sesionesFinalizadas: List<SesionEntrenamiento> = emptyList(),
    val historialPeso: List<RegistroPesoCorporal> = emptyList(),
    val ejercicioFavoritoNombre: String? = null,
    val ejercicioFavoritoVeces: Int = 0,
    val totalEntrenamientos: Int = 0,
    val tonelajeTotalHistoricoLbs: Double = 0.0,
    val tonelajeSemanalLbs: Double = 0.0,
    val pesoActualLbs: Double? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val sesionRepository: SesionEntrenamientoRepository,
    private val pesoRepository: RegistroPesoCorporalRepository,
    private val ejercicioRepository: EjercicioRepository,
    private val calcularVolumenTotalSesionUseCase: CalcularVolumenTotalSesionUseCase
) : ViewModel() {

    val uiState: StateFlow<AnalyticsUiState> = combine(
        sesionRepository.getHistorialSesiones(),
        pesoRepository.getHistorialPeso(),
        ejercicioRepository.getEjercicios()
    ) { sesiones, pesos, ejercicios ->
        val finalizadas = sesiones.filter { it.estado == EstadoSesion.FINALIZADA }
        val totalEntrenos = finalizadas.size

        var tonelajeHistorico = 0.0
        var tonelajeSemana = 0.0

        val ahora = System.currentTimeMillis()
        val unaSemanaAtras = ahora - (7L * 24 * 60 * 60 * 1000)

        val frecuenciaEjercicios = mutableMapOf<String, Int>()

        finalizadas.forEach { sesion ->
            val vol = calcularVolumenTotalSesionUseCase(sesion)
            tonelajeHistorico += vol
            if (sesion.fechaInicioEpochMs >= unaSemanaAtras) {
                tonelajeSemana += vol
            }
            sesion.series.forEach { serie ->
                val count = frecuenciaEjercicios.getOrDefault(serie.ejercicioId, 0)
                frecuenciaEjercicios[serie.ejercicioId] = count + 1
            }
        }

        val ejercicioFavId = frecuenciaEjercicios.maxByOrNull { it.value }?.key
        val mapEjercicios = ejercicios.associateBy { it.id }
        val ejercicioFavNombre = ejercicioFavId?.let { mapEjercicios[it]?.nombre }
        val ejercicioFavCount = ejercicioFavId?.let { frecuenciaEjercicios[it] } ?: 0

        val pesoActual = pesos.firstOrNull()?.pesoLbs

        AnalyticsUiState(
            sesionesFinalizadas = finalizadas,
            historialPeso = pesos,
            ejercicioFavoritoNombre = ejercicioFavNombre,
            ejercicioFavoritoVeces = ejercicioFavCount,
            totalEntrenamientos = totalEntrenos,
            tonelajeTotalHistoricoLbs = tonelajeHistorico,
            tonelajeSemanalLbs = tonelajeSemana,
            pesoActualLbs = pesoActual,
            isLoading = false
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsUiState(isLoading = true)
    )
}
