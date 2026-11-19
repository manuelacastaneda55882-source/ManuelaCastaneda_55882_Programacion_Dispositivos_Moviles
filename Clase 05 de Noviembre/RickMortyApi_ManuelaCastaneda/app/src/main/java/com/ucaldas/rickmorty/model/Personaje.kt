package com.ucaldas.rickmorty.model

import com.google.gson.annotations.SerializedName

data class Personaje(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val gender: String?,
    @SerializedName("image") val imagenUrl: String?
)

data class PersonajesResponse(val results: List<Personaje>)
