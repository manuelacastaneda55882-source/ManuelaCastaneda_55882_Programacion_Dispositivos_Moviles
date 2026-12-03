package com.manuelacastaneda.holocron.ui.planetas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.manuelacastaneda.holocron.HolocronApp
import com.manuelacastaneda.holocron.data.repository.StarWarsRepository
import com.manuelacastaneda.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlanetasViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PlanetasUiState>(PlanetasUiState.Loading)
    val uiState: StateFlow<PlanetasUiState> = _uiState.asStateFlow()

    private var paginaActual = 1

    init { cargarPrimeraPagina() }

    fun reintentar() = cargarPrimeraPagina()

    private fun cargarPrimeraPagina() {
        viewModelScope.launch {
            _uiState.value = PlanetasUiState.Loading
            paginaActual = 1
            _uiState.value = repository.obtenerPlanetas(paginaActual).fold(
                onSuccess = {
                    if (it.planetas.isEmpty()) PlanetasUiState.Empty
                    else PlanetasUiState.Success(it.planetas, it.hayMas)
                },
                onFailure = { PlanetasUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun cargarMas() {
        val estado = _uiState.value
        if (estado !is PlanetasUiState.Success || !estado.hayMas || estado.cargandoMas) return

        _uiState.value = estado.copy(cargandoMas = true, errorPaginacion = null)
        val siguientePagina = paginaActual + 1

        viewModelScope.launch {
            _uiState.value = repository.obtenerPlanetas(siguientePagina).fold(
                onSuccess = { pagina ->
                    paginaActual = siguientePagina
                    val idsActuales = estado.planetas.map { it.id }.toSet()
                    estado.copy(
                        planetas = estado.planetas + pagina.planetas.filterNot { it.id in idsActuales },
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null
                    )
                },
                onFailure = {
                    estado.copy(cargandoMas = false, errorPaginacion = it.aMensajeUsuario())
                }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PlanetasViewModel(app.container.repository)
            }
        }
    }
}
