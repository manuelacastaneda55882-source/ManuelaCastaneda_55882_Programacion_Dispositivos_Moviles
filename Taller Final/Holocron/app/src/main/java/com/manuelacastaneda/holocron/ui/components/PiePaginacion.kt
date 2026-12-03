package com.manuelacastaneda.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun PiePaginacion(
    hayMas: Boolean,
    cargandoMas: Boolean,
    errorPaginacion: String?,
    onCargarMas: () -> Unit
) {
    if (!hayMas) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when {
            cargandoMas -> CircularProgressIndicator(modifier = Modifier.size(28.dp))
            errorPaginacion != null -> {
                Text(
                    errorPaginacion,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(onClick = onCargarMas) { Text("Intentar de nuevo") }
            }
            else -> OutlinedButton(onClick = onCargarMas) { Text("Cargar más") }
        }
    }
}
