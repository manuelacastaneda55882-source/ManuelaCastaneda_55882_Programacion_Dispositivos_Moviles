package com.manuelacastaneda.lugaresmvvm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ModeloVistaHeroes : ViewModel() {

    private val _elementos = MutableStateFlow<List<Elemento>>(emptyList())
    val elementos: StateFlow<List<Elemento>> = _elementos

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda

    val elementosFiltrados: StateFlow<List<Elemento>> =
        combine(_elementos, _textoBusqueda) { lista, texto ->
            if (texto.isBlank()) lista
            else lista.filter { it.nombre.contains(texto, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cantidadFavoritos: StateFlow<Int> =
        _elementos.map { lista -> lista.count { it.esFavorito } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        cargarElementos()
    }

    fun cargarElementos() {
        viewModelScope.launch {
            _cargando.value = true
            delay(1000)
            _elementos.value = obtenerSuperheroes()
            _cargando.value = false
        }
    }

    fun cambiarBusqueda(texto: String) {
        _textoBusqueda.value = texto
    }

    fun marcarFavorito(id: Int) {
        _elementos.value = _elementos.value.map {
            if (it.id == id) it.copy(esFavorito = !it.esFavorito) else it
        }
    }

    fun elementoPorId(id: Int): Flow<Elemento?> =
        _elementos.map { lista -> lista.firstOrNull { it.id == id } }
}
