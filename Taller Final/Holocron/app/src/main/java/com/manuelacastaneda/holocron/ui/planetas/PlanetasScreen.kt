package com.manuelacastaneda.holocron.ui.planetas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manuelacastaneda.holocron.data.model.Planeta
import com.manuelacastaneda.holocron.ui.components.BarraSuperior
import com.manuelacastaneda.holocron.ui.components.EmptyView
import com.manuelacastaneda.holocron.ui.components.ErrorView
import com.manuelacastaneda.holocron.ui.components.LoadingView
import com.manuelacastaneda.holocron.ui.components.PiePaginacion
import com.manuelacastaneda.holocron.ui.components.climaLegible
import com.manuelacastaneda.holocron.ui.components.poblacionLegible

@Composable
fun PlanetasScreen(
    onVolver: () -> Unit,
    viewModel: PlanetasViewModel = viewModel(factory = PlanetasViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { BarraSuperior("Planetas", onVolver) }) { relleno ->
        val modificador = Modifier
            .padding(relleno)
            .fillMaxSize()
        when (val actual = estado) {
            PlanetasUiState.Loading -> LoadingView(modificador)
            PlanetasUiState.Empty -> EmptyView("El Holocrón no tiene planetas registrados", modificador)
            is PlanetasUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar, modificador)
            is PlanetasUiState.Success -> LazyColumn(
                modifier = modificador,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(actual.planetas, key = { it.id }) { planeta ->
                    TarjetaPlaneta(planeta)
                }
                item {
                    PiePaginacion(
                        hayMas = actual.hayMas,
                        cargandoMas = actual.cargandoMas,
                        errorPaginacion = actual.errorPaginacion,
                        onCargarMas = viewModel::cargarMas
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaPlaneta(planeta: Planeta) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(planeta.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Clima: ${climaLegible(planeta.clima)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Población: ${poblacionLegible(planeta.poblacion)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
