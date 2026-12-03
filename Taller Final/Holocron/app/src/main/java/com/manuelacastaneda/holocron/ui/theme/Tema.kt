package com.manuelacastaneda.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CoralHolocron = Color(0xFFE8735F)
val CoralClaro = Color(0xFFF4A391)
val FondoDurazno = Color(0xFFFFF1EC)
val TarjetaDurazno = Color(0xFFFFDCD2)
val CafeRojizo = Color(0xFF5A2A20)
val CafeSuave = Color(0xFF8A5446)
val Blanco = Color(0xFFFFFFFF)

private val esquemaCoral = lightColorScheme(
    primary = CoralHolocron,
    onPrimary = Blanco,
    secondary = CafeSuave,
    onSecondary = Blanco,
    background = FondoDurazno,
    onBackground = CafeRojizo,
    surface = FondoDurazno,
    onSurface = CafeRojizo,
    surfaceVariant = TarjetaDurazno,
    onSurfaceVariant = CafeSuave,
    surfaceContainer = TarjetaDurazno,
    surfaceContainerHigh = TarjetaDurazno,
    surfaceContainerHighest = TarjetaDurazno,
    outline = CoralClaro,
    outlineVariant = CoralClaro,
    error = Color(0xFFB3261E)
)

@Composable
fun HolocronTema(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquemaCoral, content = contenido)
}
