package com.manuelacastaneda.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manuelacastaneda.holocron.data.model.DetallePersonaje
import com.manuelacastaneda.holocron.ui.components.BarraSuperior
import com.manuelacastaneda.holocron.ui.components.DESCONOCIDO
import com.manuelacastaneda.holocron.ui.components.ErrorView
import com.manuelacastaneda.holocron.ui.components.LoadingView
import com.manuelacastaneda.holocron.ui.components.alturaLegible
import com.manuelacastaneda.holocron.ui.components.generoLegible
import com.manuelacastaneda.holocron.ui.components.masaLegible

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    LaunchedEffect(id) { viewModel.cargar(id) }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { BarraSuperior("Detalle del personaje", onVolver) }) { relleno ->
        val modificador = Modifier
            .padding(relleno)
            .fillMaxSize()
        when (val actual = estado) {
            DetalleUiState.Loading -> LoadingView(modificador)
            is DetalleUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar, modificador)
            is DetalleUiState.Success -> ContenidoDetalle(actual.detalle, modificador)
        }
    }
}

@Composable
private fun ContenidoDetalle(detalle: DetallePersonaje, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            detalle.nombre,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                FilaDato("Altura", alturaLegible(detalle.alturaCm))
                HorizontalDivider()
                FilaDato("Peso", masaLegible(detalle.masaKg))
                HorizontalDivider()
                FilaDato("Año de nacimiento", detalle.anioNacimiento ?: DESCONOCIDO)
                HorizontalDivider()
                FilaDato("Género", generoLegible(detalle.genero))
                HorizontalDivider()
                FilaDato("Planeta natal", detalle.planetaNatal)
            }
        }
        Text(
            "Películas (${detalle.peliculas.size})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                detalle.peliculas.forEach { titulo ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(titulo, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontWeight = FontWeight.SemiBold)
    }
}
