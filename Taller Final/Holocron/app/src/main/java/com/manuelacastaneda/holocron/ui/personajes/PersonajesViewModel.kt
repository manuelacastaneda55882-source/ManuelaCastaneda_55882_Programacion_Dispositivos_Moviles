package com.manuelacastaneda.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.manuelacastaneda.holocron.HolocronApp
import com.manuelacastaneda.holocron.data.repository.StarWarsRepository
import com.manuelacastaneda.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""
    private var trabajoActual: Job? = null

    init { cargarPrimeraPagina() }

    private fun cargarPrimeraPagina() {
        trabajoActual?.cancel()
        trabajoActual = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { PersonajesUiState.Success(it.personajes, it.hayMas) },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun cargarMas() {
        val estado = _uiState.value
        if (estado !is PersonajesUiState.Success || !estado.hayMas || estado.cargandoMas) return

        _uiState.value = estado.copy(cargandoMas = true, errorPaginacion = null)
        val siguientePagina = paginaActual + 1

        trabajoActual = viewModelScope.launch {
            _uiState.value = repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { pagina ->
                    paginaActual = siguientePagina
                    val idsActuales = estado.personajes.map { it.id }.toSet()
                    val nuevos = pagina.personajes.filterNot { it.id in idsActuales }
                    estado.copy(
                        personajes = estado.personajes + nuevos,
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

    fun buscar(texto: String) {
        val consulta = texto.trim()
        ultimaConsulta = consulta
        if (consulta.isEmpty()) {
            cargarPrimeraPagina()
            return
        }

        trabajoActual?.cancel()
        trabajoActual = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            _uiState.value = repository.buscarPersonajes(consulta).fold(
                onSuccess = { encontrados ->
                    if (encontrados.isEmpty()) PersonajesUiState.Empty(consulta)
                    else PersonajesUiState.Success(encontrados, hayMas = false)
                },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun reintentar() {
        if (ultimaConsulta.isEmpty()) cargarPrimeraPagina() else buscar(ultimaConsulta)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
