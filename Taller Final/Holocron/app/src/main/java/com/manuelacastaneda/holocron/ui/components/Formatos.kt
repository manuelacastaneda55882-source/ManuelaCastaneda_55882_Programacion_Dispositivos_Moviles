package com.manuelacastaneda.holocron.ui.components

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localEspanol: Locale = Locale.forLanguageTag("es-CO")

private val formatoNumero: NumberFormat = NumberFormat.getNumberInstance(localEspanol).apply {
    maximumFractionDigits = 1
}

private val formatoFecha: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", localEspanol)

const val DESCONOCIDO = "Desconocido"

fun alturaLegible(alturaCm: Int?): String =
    alturaCm?.let { "$it cm" } ?: DESCONOCIDO

fun masaLegible(masaKg: Double?): String =
    masaKg?.let { "${formatoNumero.format(it)} kg" } ?: DESCONOCIDO

fun poblacionLegible(poblacion: Long?): String =
    poblacion?.let { "${formatoNumero.format(it)} habitantes" } ?: "Desconocida"

fun fechaLegible(fecha: String): String =
    runCatching { LocalDate.parse(fecha).format(formatoFecha) }.getOrDefault(fecha)

fun generoLegible(genero: String): String = when (genero.trim().lowercase()) {
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    "n/a", "none" -> "No aplica"
    else -> DESCONOCIDO
}

fun climaLegible(clima: String?): String {
    if (clima == null) return DESCONOCIDO
    val traducciones = mapOf(
        "arid" to "árido",
        "temperate" to "templado",
        "tropical" to "tropical",
        "frozen" to "helado",
        "murky" to "turbio",
        "hot" to "caluroso",
        "humid" to "húmedo",
        "windy" to "ventoso",
        "polluted" to "contaminado",
        "artificial temperate" to "templado artificial",
        "frigid" to "gélido",
        "rocky" to "rocoso",
        "superheated" to "sobrecalentado",
        "subarctic" to "subártico",
        "arctic" to "ártico",
        "moist" to "húmedo",
        "mild" to "suave"
    )
    return clima.split(",")
        .map { parte -> parte.trim().let { traducciones[it] ?: it } }
        .joinToString(", ")
        .replaceFirstChar { it.uppercase() }
}
