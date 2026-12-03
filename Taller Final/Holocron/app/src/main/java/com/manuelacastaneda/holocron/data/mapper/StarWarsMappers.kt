package com.manuelacastaneda.holocron.data.mapper

import com.manuelacastaneda.holocron.data.model.DetallePersonaje
import com.manuelacastaneda.holocron.data.model.PaginaPersonajes
import com.manuelacastaneda.holocron.data.model.PaginaPlanetas
import com.manuelacastaneda.holocron.data.model.Pelicula
import com.manuelacastaneda.holocron.data.model.Personaje
import com.manuelacastaneda.holocron.data.model.Planeta
import com.manuelacastaneda.holocron.data.remote.dto.PageDto
import com.manuelacastaneda.holocron.data.remote.dto.PeliculaDto
import com.manuelacastaneda.holocron.data.remote.dto.PersonajeDto
import com.manuelacastaneda.holocron.data.remote.dto.PlanetaDto
import kotlin.math.roundToInt

private val valoresDesconocidos = setOf("unknown", "n/a")

fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

fun String.aLongONull(): Long? = replace(",", "").toLongOrNull()

fun String.textoONull(): String? =
    takeUnless { it.isBlank() || it.trim().lowercase() in valoresDesconocidos }

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aDoubleONull()?.roundToInt(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear.textoONull(),
        genero = gender,
        planetaNatal = planeta,
        peliculas = peliculas
    )

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)

fun PlanetaDto.toPlaneta(): Planeta = Planeta(
    id = url.idDesdeUrl(),
    nombre = name,
    clima = climate.textoONull(),
    poblacion = population.aLongONull()
)

fun PageDto<PlanetaDto>.toPaginaPlanetas(): PaginaPlanetas = PaginaPlanetas(
    planetas = results.map { it.toPlaneta() },
    hayMas = next != null
)
