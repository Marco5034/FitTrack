package com.example.fittrack.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.SesionEntrenamiento
import com.example.fittrack.domain.repository.EjercicioRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import com.example.fittrack.domain.usecase.analytics.CalcularVolumenTotalSesionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val sesionesFinalizadas: List<SesionEntrenamiento> = emptyList(),
    val ejerciciosMap: Map<String, Ejercicio> = emptyMap(),
    val toneladasPorSesionMap: Map<String, Double> = emptyMap(),
    val isLoading: Boolean = false
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sesionRepository: SesionEntrenamientoRepository,
    private val ejercicioRepository: EjercicioRepository,
    private val calcularVolumenTotalSesionUseCase: CalcularVolumenTotalSesionUseCase
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        sesionRepository.getHistorialSesiones(),
        ejercicioRepository.getEjercicios()
    ) { sesiones, ejercicios ->
        val mapEjercicios = ejercicios.associateBy { it.id }
        val finalizadas = sesiones.filter { it.estado == com.example.fittrack.domain.model.EstadoSesion.FINALIZADA }
        val tonelajeMap = finalizadas.associate { sesion ->
            sesion.id to calcularVolumenTotalSesionUseCase(sesion)
        }

        HistoryUiState(
            sesionesFinalizadas = finalizadas,
            ejerciciosMap = mapEjercicios,
            toneladasPorSesionMap = tonelajeMap,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(isLoading = true)
    )
}
