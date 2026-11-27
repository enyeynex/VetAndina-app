package pe.upeu.vetandina.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.upeu.vetandina.dominio.Cita

/** Tarea 2: la pantalla dibuja según el estado; cada estado tiene su propia vista. */
@Composable
fun CitasPantalla(vm: CitasViewModel, alSalir: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargar() }                 // al entrar, pide las citas

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Citas de hoy", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = alSalir) { Text("Salir") }
        }
        Spacer(Modifier.height(12.dp))
        when (val e = estado) {
            UiState.Cargando -> Centro { CircularProgressIndicator() }
            UiState.Vacia -> Centro { Text("No hay citas programadas para hoy.") }
            is UiState.Error -> Centro {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(e.mensaje, color = MaterialTheme.colorScheme.error)
                    Button(onClick = vm::cargar) { Text("Reintentar") }
                }
            }
            is UiState.Exito -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(e.citas, key = { it.id }) { FilaCita(it) }
            }
        }
    }
}

@Composable
private fun FilaCita(cita: Cita) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("${cita.fechaHora.substringAfter('T')} · ${cita.mascota} (${cita.especie})",
                style = MaterialTheme.typography.titleMedium)
            Text("Dueño: ${cita.duenio}")
            Text("Motivo: ${cita.motivo}")
            Text(cita.estado, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun Centro(contenido: @Composable () -> Unit) =
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { contenido() }
