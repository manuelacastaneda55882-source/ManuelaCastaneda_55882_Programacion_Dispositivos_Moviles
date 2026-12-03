package com.manuelacastaneda.holocron

import com.manuelacastaneda.holocron.data.mapper.aDoubleONull
import com.manuelacastaneda.holocron.data.mapper.idDesdeUrl
import com.manuelacastaneda.holocron.data.mapper.textoONull
import com.manuelacastaneda.holocron.data.mapper.toDetalle
import com.manuelacastaneda.holocron.data.remote.dto.PersonajeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StarWarsMappersTest {

    @Test
    fun `extrae el id de la url de un personaje`() {
        assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())
    }

    @Test
    fun `extrae el id de la url de un planeta`() {
        assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())
    }

    @Test
    fun `convierte numero con coma de miles`() {
        assertEquals(1358.0, "1,358".aDoubleONull())
    }

    @Test
    fun `convierte unknown en null`() {
        assertNull("unknown".aDoubleONull())
        assertNull("unknown".textoONull())
        assertNull("n/a".textoONull())
    }

    @Test
    fun `el detalle de jabba queda limpio`() {
        val jabba = PersonajeDto(
            name = "Jabba Desilijic Tiure",
            height = "175",
            mass = "1,358",
            birthYear = "600BBY",
            gender = "hermaphrodite",
            homeworld = "https://swapi.dev/api/planets/24/",
            films = emptyList(),
            url = "https://swapi.dev/api/people/16/"
        )
        val detalle = jabba.toDetalle(planeta = "Nal Hutta", peliculas = emptyList())
        assertEquals(16, detalle.id)
        assertEquals(175, detalle.alturaCm)
        assertEquals(1358.0, detalle.masaKg)
    }
}
