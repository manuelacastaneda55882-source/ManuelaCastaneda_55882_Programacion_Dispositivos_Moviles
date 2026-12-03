package com.manuelacastaneda.holocron.ui.planetas

import com.manuelacastaneda.holocron.data.model.Planeta

sealed interface PlanetasUiState {
    data object Loading : PlanetasUiState
    data class Success(
        val planetas: List<Planeta>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PlanetasUiState
    data object Empty : PlanetasUiState
    data class Error(val mensaje: String) : PlanetasUiState
}
