package com.manuelacastaneda.parcialclase1510

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColoresClaros = lightColorScheme(
    primary = Color(0xFFB0306A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9E4),
    onPrimaryContainer = Color(0xFF3E0021),
    secondary = Color(0xFF7E57C2),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEADDFF),
    onSecondaryContainer = Color(0xFF25005A),
    background = Color(0xFFFFF7F9),
    onBackground = Color(0xFF22191C),
    surface = Color(0xFFFFF7F9),
    onSurface = Color(0xFF22191C),
    surfaceVariant = Color(0xFFF2DDE3),
    onSurfaceVariant = Color(0xFF514347),
    outline = Color(0xFF837377),
    surfaceContainerHighest = Color(0xFFF3E1E6)
)

private val ColoresOscuros = darkColorScheme(
    primary = Color(0xFFFFB0CB),
    onPrimary = Color(0xFF640037),
    primaryContainer = Color(0xFF8D1550),
    onPrimaryContainer = Color(0xFFFFD9E4),
    secondary = Color(0xFFD0BCFF),
    onSecondary = Color(0xFF3B1A78),
    secondaryContainer = Color(0xFF5E3C9E),
    onSecondaryContainer = Color(0xFFEADDFF),
    background = Color(0xFF1A1114),
    onBackground = Color(0xFFF0DEE2),
    surface = Color(0xFF1A1114),
    onSurface = Color(0xFFF0DEE2),
    surfaceVariant = Color(0xFF514347),
    onSurfaceVariant = Color(0xFFD5C2C7),
    outline = Color(0xFF9E8C91),
    surfaceContainerHighest = Color(0xFF3C2E33)
)

@Composable
fun TemaParcial(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) ColoresOscuros else ColoresClaros,
        content = contenido
    )
}
