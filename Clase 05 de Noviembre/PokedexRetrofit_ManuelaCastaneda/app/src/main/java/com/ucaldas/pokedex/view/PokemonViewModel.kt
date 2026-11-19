package com.ucaldas.pokedex.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucaldas.pokedex.repository.PokemonRepository
import com.ucaldas.pokedex.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonViewModel(
    private val repository: PokemonRepository = PokemonRepository(RetrofitInstance.pokemonApi)
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = repository.getPokemonCards().fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error("No se pudo cargar. Reintenta.") }
            )
        }
    }
}
