package com.manuelacastaneda.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manuelacastaneda.holocron.data.model.Pelicula
import com.manuelacastaneda.holocron.ui.components.BarraSuperior
import com.manuelacastaneda.holocron.ui.components.ErrorView
import com.manuelacastaneda.holocron.ui.components.LoadingView
import com.manuelacastaneda.holocron.ui.components.fechaLegible

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { BarraSuperior("Películas", onVolver) }) { relleno ->
        val modificador = Modifier
            .padding(relleno)
            .fillMaxSize()
        when (val actual = estado) {
            PeliculasUiState.Loading -> LoadingView(modificador)
            is PeliculasUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar, modificador)
            is PeliculasUiState.Success -> LazyColumn(
                modifier = modificador,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(actual.peliculas, key = { it.id }) { pelicula ->
                    TarjetaPelicula(pelicula)
                }
            }
        }
    }
}

@Composable
private fun TarjetaPelicula(pelicula: Pelicula) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Director: ${pelicula.director}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                "Estreno: ${fechaLegible(pelicula.fechaEstreno)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
