package com.manuelacastaneda.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AmarilloHolocron = Color(0xFFFFE81F)
val FondoEspacio = Color(0xFF0B0B10)
val SuperficieNave = Color(0xFF1B1B24)
val GrisEstelar = Color(0xFFB8B8C8)

private val esquemaOscuro = darkColorScheme(
    primary = AmarilloHolocron,
    onPrimary = Color.Black,
    secondary = AmarilloHolocron,
    onSecondary = Color.Black,
    background = FondoEspacio,
    onBackground = Color.White,
    surface = FondoEspacio,
    onSurface = Color.White,
    surfaceVariant = SuperficieNave,
    onSurfaceVariant = GrisEstelar,
    surfaceContainer = SuperficieNave,
    surfaceContainerHigh = SuperficieNave,
    surfaceContainerHighest = SuperficieNave,
    error = Color(0xFFFF6B6B)
)

@Composable
fun HolocronTema(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquemaOscuro, content = contenido)
}
