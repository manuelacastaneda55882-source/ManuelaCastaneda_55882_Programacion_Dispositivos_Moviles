package com.ucaldas.rickmorty.repository

import com.ucaldas.rickmorty.model.Personaje
import com.ucaldas.rickmorty.model.PersonajesResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface RickMortyApi {
    @GET("character")
    suspend fun obtenerPersonajes(): PersonajesResponse

    @GET("character/{id}")
    suspend fun obtenerPersonaje(@Path("id") id: Int): Personaje
}
