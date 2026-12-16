package com.example.fittrack.presentation.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.domain.model.Ejercicio
import com.example.fittrack.domain.model.Equipamiento
import com.example.fittrack.domain.model.GrupoMuscular
import com.example.fittrack.domain.repository.EjercicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ExerciseUiState(
    val ejercicios: List<Ejercicio> = emptyList(),
    val filtroGrupoMuscular: GrupoMuscular? = null,
    val filtroBusqueda: String = "",
    val isLoading: Boolean = false
)

@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val ejercicioRepository: EjercicioRepository
) : ViewModel() {

    private val _filtroGrupo = MutableStateFlow<GrupoMuscular?>(null)
    private val _filtroBusqueda = MutableStateFlow("")

    val uiState: StateFlow<ExerciseUiState> = combine(
        ejercicioRepository.getEjercicios(),
        _filtroGrupo,
        _filtroBusqueda
    ) { ejercicios, grupo, query ->
        val filtrados = ejercicios.filter { ej ->
            val coincideGrupo = grupo == null || ej.grupoMuscularPrincipal == grupo || ej.gruposMuscularesSecundarios.contains(grupo)
            val coincideQuery = query.isBlank() || ej.nombre.contains(query, ignoreCase = true)
            coincideGrupo && coincideQuery
        }
        ExerciseUiState(
            ejercicios = filtrados,
            filtroGrupoMuscular = grupo,
            filtroBusqueda = query,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExerciseUiState(isLoading = true)
    )

    fun onGrupoMuscularSelected(grupo: GrupoMuscular?) {
        _filtroGrupo.value = grupo
    }

    fun onBusquedaChanged(query: String) {
        _filtroBusqueda.value = query
    }

    fun crearEjercicioPersonalizado(
        nombre: String,
        grupoMuscular: GrupoMuscular,
        equipamiento: Equipamiento,
        descripcion: String
    ) {
        viewModelScope.launch {
            if (nombre.isBlank()) return@launch
            val nuevo = Ejercicio(
                id = UUID.randomUUID().toString(),
                nombre = nombre.trim(),
                grupoMuscularPrincipal = grupoMuscular,
                equipamiento = equipamiento,
                descripcion = descripcion.trim(),
                esPersonalizado = true
            )
            ejercicioRepository.insertEjercicio(nuevo)
        }
    }
}
