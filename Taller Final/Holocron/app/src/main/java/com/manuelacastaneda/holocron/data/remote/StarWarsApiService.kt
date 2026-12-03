package com.manuelacastaneda.holocron.data.remote

import com.manuelacastaneda.holocron.data.remote.dto.PageDto
import com.manuelacastaneda.holocron.data.remote.dto.PeliculaDto
import com.manuelacastaneda.holocron.data.remote.dto.PersonajeDto
import com.manuelacastaneda.holocron.data.remote.dto.PlanetaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StarWarsApiService {

    @GET("people/")
    suspend fun getPersonajes(@Query("page") page: Int): PageDto<PersonajeDto>

    @GET("people/")
    suspend fun buscarPersonajes(@Query("search") texto: String): PageDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun getPersonaje(@Path("id") id: Int): PersonajeDto

    @GET("planets/{id}/")
    suspend fun getPlaneta(@Path("id") id: Int): PlanetaDto

    @GET("planets/")
    suspend fun getPlanetas(@Query("page") page: Int): PageDto<PlanetaDto>

    @GET("films/")
    suspend fun getPeliculas(): PageDto<PeliculaDto>

    @GET("films/{id}/")
    suspend fun getPelicula(@Path("id") id: Int): PeliculaDto
}
