package com.example.fittrack.presentation.bodyweight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.domain.model.RegistroPesoCorporal
import com.example.fittrack.domain.repository.RegistroPesoCorporalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class BodyWeightUiState(
    val historialPeso: List<RegistroPesoCorporal> = emptyList(),
    val pesoActualLbs: Double? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class BodyWeightViewModel @Inject constructor(
    private val repository: RegistroPesoCorporalRepository
) : ViewModel() {

    val uiState: StateFlow<BodyWeightUiState> = repository.getHistorialPeso().map { historial ->
        BodyWeightUiState(
            historialPeso = historial,
            pesoActualLbs = historial.firstOrNull()?.pesoLbs,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BodyWeightUiState(isLoading = true)
    )

    fun registrarPeso(pesoLbs: Double, notas: String = "") {
        viewModelScope.launch {
            if (pesoLbs <= 0.0) return@launch
            val registro = RegistroPesoCorporal(
                id = UUID.randomUUID().toString(),
                fechaHoraEpochMs = System.currentTimeMillis(),
                pesoLbs = pesoLbs,
                notas = notas.trim()
            )
            repository.registrarPeso(registro)
        }
    }

    fun eliminarRegistro(id: String) {
        viewModelScope.launch {
            repository.eliminarRegistroPeso(id)
        }
    }
}
