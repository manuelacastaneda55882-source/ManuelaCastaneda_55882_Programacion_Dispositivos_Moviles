package com.ucaldas.pokedex.view

import com.ucaldas.pokedex.model.PokemonCard

sealed interface UiState {
    data object Loading : UiState
    data class Success(val items: List<PokemonCard>) : UiState
    data class Error(val message: String) : UiState
}
