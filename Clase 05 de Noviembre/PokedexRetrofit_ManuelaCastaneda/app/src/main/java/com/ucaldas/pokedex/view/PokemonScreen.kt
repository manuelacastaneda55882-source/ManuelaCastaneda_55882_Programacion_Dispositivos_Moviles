package com.ucaldas.pokedex.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ucaldas.pokedex.model.PokemonCard

@Composable
fun PokemonScreen(
    modifier: Modifier = Modifier,
    viewModel: PokemonViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val current = uiState) {
            UiState.Loading -> CircularProgressIndicator()

            is UiState.Success -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(current.items, key = { it.name }) { pokemon ->
                    PokemonCardRow(pokemon)
                }
            }

            is UiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(current.message)
                Spacer(Modifier.height(8.dp))
                Button(onClick = viewModel::cargar) { Text("Reintentar") }
            }
        }
    }
}

@Composable
fun PokemonCardRow(pokemon: PokemonCard) {
    var failed by remember(pokemon.imageUrl) { mutableStateOf(false) }
    var loading by remember(pokemon.imageUrl) { mutableStateOf(true) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
            if (pokemon.imageUrl == null || failed) {
                Text("Sin imagen")
            } else {
                AsyncImage(
                    model = pokemon.imageUrl,
                    contentDescription = "Imagen de ${pokemon.name}",
                    modifier = Modifier.size(80.dp),
                    onLoading = { loading = true },
                    onSuccess = { loading = false },
                    onError = { failed = true }
                )
                if (loading) CircularProgressIndicator()
            }
        }
        Text(pokemon.name, Modifier.padding(16.dp))
    }
}
