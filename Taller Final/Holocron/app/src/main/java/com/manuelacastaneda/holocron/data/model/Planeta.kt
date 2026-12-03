package com.manuelacastaneda.holocron.data.model

data class Planeta(
    val id: Int,
    val nombre: String,
    val clima: String?,
    val poblacion: Long?
)

data class PaginaPlanetas(val planetas: List<Planeta>, val hayMas: Boolean)
