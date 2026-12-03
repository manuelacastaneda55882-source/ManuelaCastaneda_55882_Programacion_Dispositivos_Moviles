package com.manuelacastaneda.holocron.ui.detalle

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

class DetalleViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var idCargado: Int? = null

    fun cargar(id: Int) {
        if (id == idCargado) return
        idCargado = id
        pedirDetalle(id)
    }

    fun reintentar() {
        idCargado?.let { pedirDetalle(it) }
    }

    private fun pedirDetalle(id: Int) {
        viewModelScope.launch {
            _uiState.value = DetalleUiState.Loading
            _uiState.value = repository.obtenerDetalle(id).fold(
                onSuccess = { DetalleUiState.Success(it) },
                onFailure = { DetalleUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}
