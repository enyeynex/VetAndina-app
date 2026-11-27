package pe.upeu.vetandina.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

/** Tarea 2: la pantalla dibuja según el estado. Tarea 4: formulario, aviso y botón Atender. */
@Composable
fun CitasPantalla(vm: CitasViewModel, alSalir: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val formulario by vm.formulario.collectAsStateWithLifecycle()
    val aviso by vm.aviso.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargar() }                 // al entrar, pide las citas

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Citas de hoy", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = alSalir) { Text("Salir") }
            }
        }
        aviso?.let { texto -> item { Aviso(texto, vm::cerrarAviso) } }
        item { Formulario(formulario, vm::cambiarFormulario, vm::registrar) }
        listaSegunEstado(estado, vm)
    }
}

/** Un bloque por estado de la clase sellada. */
private fun LazyListScope.listaSegunEstado(estado: UiState, vm: CitasViewModel) {
    when (estado) {
        UiState.Cargando -> item { Centro { CircularProgressIndicator() } }
        UiState.Vacia -> item { Centro { Text("No hay citas programadas para hoy.") } }
        is UiState.Error -> item {
            Centro {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                    Button(onClick = vm::cargar) { Text("Reintentar") }
                }
            }
        }
        is UiState.Exito -> {
            // Tarea 5: se distingue lo guardado en el equipo de lo recién sincronizado.
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        estado.nota, modifier = Modifier.weight(1f),
                        color = if (estado.datosLocales) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary,
                    )
                    TextButton(onClick = vm::cargar) { Text("Actualizar") }
                }
            }
            items(estado.citas, key = { it.id }) { FilaCita(it, vm::atender) }
        }
    }
}

@Composable
private fun Formulario(f: FormularioCita, cambiar: (FormularioCita) -> Unit, registrar: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Nueva cita", style = MaterialTheme.typography.titleMedium)
            Campo("Mascota", f.mascota, f.errores["mascota"]) { cambiar(f.copy(mascota = it)) }
            Campo("Especie (PERRO, GATO...)", f.especie, f.errores["especie"]) { cambiar(f.copy(especie = it)) }
            Campo("Dueño", f.duenio, f.errores["duenio"]) { cambiar(f.copy(duenio = it)) }
            // Tarea 4: el 400 de fecha_hora aparece debajo de ESTE campo.
            Campo("Fecha y hora (AAAA-MM-DDTHH:MM)", f.fechaHora, f.errores["fecha_hora"]) { cambiar(f.copy(fechaHora = it)) }
            Campo("Motivo", f.motivo, f.errores["motivo"]) { cambiar(f.copy(motivo = it)) }
            Button(onClick = registrar, enabled = !f.enviando, modifier = Modifier.fillMaxWidth()) {
                Text(if (f.enviando) "Registrando..." else "Registrar cita")
            }
        }
    }
}

@Composable
private fun Campo(etiqueta: String, valor: String, error: String?, cambiar: (String) -> Unit) {
    OutlinedTextField(
        value = valor, onValueChange = cambiar, modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) }, singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },     // mensaje del servicio junto al campo
    )
}

@Composable
private fun Aviso(texto: String, cerrar: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.secondaryContainer)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(texto, Modifier.weight(1f))
            TextButton(onClick = cerrar) { Text("OK") }
        }
    }
}

@Composable
private fun FilaCita(cita: Cita, atender: (Long) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("${cita.fechaHora.substringAfter('T')} · ${cita.mascota} (${cita.especie})",
                style = MaterialTheme.typography.titleMedium)
            Text("Dueño: ${cita.duenio}")
            Text("Motivo: ${cita.motivo}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(cita.estado, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                if (cita.estado == "PROGRAMADA") TextButton(onClick = { atender(cita.id) }) { Text("Atender") }
            }
        }
    }
}

@Composable
private fun Centro(contenido: @Composable () -> Unit) =
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { contenido() }
