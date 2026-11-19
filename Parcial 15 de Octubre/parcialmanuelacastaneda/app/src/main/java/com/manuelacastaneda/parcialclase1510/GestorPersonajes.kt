package com.manuelacastaneda.parcialclase1510

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GestorPersonajes : ViewModel() {

    private val _heroes = MutableStateFlow<List<Personaje>>(emptyList())
    private val _villanos = MutableStateFlow<List<Personaje>>(emptyList())

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda

    private val _verVillanos = MutableStateFlow(false)
    val verVillanos: StateFlow<Boolean> = _verVillanos

    val elementosFiltrados: StateFlow<List<Personaje>> =
        combine(_heroes, _villanos, _verVillanos, _textoBusqueda) { heroes, villanos, verVillanos, texto ->
            val lista = if (verVillanos) villanos else heroes
            if (texto.isBlank()) lista
            else lista.filter { it.nombre.contains(texto, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        cargarElementos()
    }

    fun cargarElementos() {
        viewModelScope.launch {
            _cargando.value = true
            delay(1000)
            _heroes.value = obtenerSuperheroes()
            _villanos.value = obtenerVillanos()
            _cargando.value = false
        }
    }

    fun cambiarBusqueda(texto: String) {
        _textoBusqueda.value = texto
    }

    fun mostrarVillanos(villanos: Boolean) {
        _verVillanos.value = villanos
    }

    fun elementoPorId(id: Int): Flow<Personaje?> =
        combine(_heroes, _villanos) { heroes, villanos ->
            (heroes + villanos).firstOrNull { it.id == id }
        }
}
