package com.manuelacastaneda.holocron.ui.personajes

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manuelacastaneda.holocron.data.model.Personaje
import com.manuelacastaneda.holocron.ui.components.BarraSuperior
import com.manuelacastaneda.holocron.ui.components.EmptyView
import com.manuelacastaneda.holocron.ui.components.ErrorView
import com.manuelacastaneda.holocron.ui.components.LoadingView
import com.manuelacastaneda.holocron.ui.components.PiePaginacion
import com.manuelacastaneda.holocron.ui.components.generoLegible

@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf("") }

    Scaffold(topBar = { BarraSuperior("Personajes", onVolver) }) { relleno ->
        Column(
            modifier = Modifier
                .padding(relleno)
                .fillMaxSize()
        ) {
            BarraBusqueda(
                texto = texto,
                onTextoCambia = { texto = it },
                onBuscar = { viewModel.buscar(texto) },
                onLimpiar = {
                    texto = ""
                    viewModel.buscar("")
                }
            )
            when (val actual = estado) {
                PersonajesUiState.Loading -> LoadingView()
                is PersonajesUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar)
                is PersonajesUiState.Empty ->
                    EmptyView("Ningún registro del Holocrón coincide con «${actual.consulta}»")
                is PersonajesUiState.Success -> ListaPersonajes(
                    estado = actual,
                    onPersonajeClick = onPersonajeClick,
                    onCargarMas = viewModel::cargarMas
                )
            }
        }
    }
}

@Composable
private fun BarraBusqueda(
    texto: String,
    onTextoCambia: (String) -> Unit,
    onBuscar: () -> Unit,
    onLimpiar: () -> Unit
) {
    val foco = LocalFocusManager.current
    val buscarYCerrarTeclado = {
        foco.clearFocus()
        onBuscar()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = onTextoCambia,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Buscar por nombre") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (texto.isNotEmpty()) {
                    IconButton(onClick = onLimpiar) {
                        Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { buscarYCerrarTeclado() })
        )
        Spacer(Modifier.width(8.dp))
        Button(onClick = buscarYCerrarTeclado) { Text("Buscar") }
    }
}

@Composable
private fun ListaPersonajes(
    estado: PersonajesUiState.Success,
    onPersonajeClick: (Int) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(estado.personajes, key = { it.id }) { personaje ->
            FilaPersonaje(personaje, onClick = { onPersonajeClick(personaje.id) })
        }
        item {
            PiePaginacion(
                hayMas = estado.hayMas,
                cargandoMas = estado.cargandoMas,
                errorPaginacion = estado.errorPaginacion,
                onCargarMas = onCargarMas
            )
        }
    }
}

@Composable
private fun FilaPersonaje(personaje: Personaje, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    personaje.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    generoLegible(personaje.genero),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
