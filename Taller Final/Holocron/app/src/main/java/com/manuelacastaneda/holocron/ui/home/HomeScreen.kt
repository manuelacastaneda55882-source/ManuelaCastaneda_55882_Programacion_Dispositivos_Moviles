package com.manuelacastaneda.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.manuelacastaneda.holocron.ui.theme.HolocronTema

@Composable
fun HomeScreen(
    onPersonajes: () -> Unit,
    onPeliculas: () -> Unit,
    onPlanetas: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Holocrón Galáctico",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Archivo de personajes, películas y planetas de Star Wars",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(40.dp))
            BotonInicio("Personajes", Icons.Filled.Person, onPersonajes, principal = true)
            Spacer(Modifier.height(12.dp))
            BotonInicio("Películas", Icons.Filled.PlayArrow, onPeliculas, principal = true)
            Spacer(Modifier.height(12.dp))
            BotonInicio("Planetas", Icons.Filled.Place, onPlanetas, principal = false)
            Spacer(Modifier.height(40.dp))
            Text(
                text = "Manuela Castañeda",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BotonInicio(texto: String, icono: ImageVector, onClick: () -> Unit, principal: Boolean) {
    val modificador = Modifier
        .fillMaxWidth()
        .height(52.dp)
    val contenido: @Composable () -> Unit = {
        Icon(icono, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.titleMedium)
    }
    if (principal) {
        Button(onClick = onClick, modifier = modificador) { contenido() }
    } else {
        OutlinedButton(onClick = onClick, modifier = modificador) { contenido() }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    HolocronTema { HomeScreen(onPersonajes = {}, onPeliculas = {}, onPlanetas = {}) }
}
