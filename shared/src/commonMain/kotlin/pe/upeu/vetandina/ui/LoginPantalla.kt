package pe.upeu.vetandina.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginPantalla(vm: LoginViewModel, alIngresar: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(estado.ingreso) {
        if (estado.ingreso) { vm.reiniciar(); alIngresar() }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text("VetAndina", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(estado.usuario, vm::cambiarUsuario, Modifier.fillMaxWidth(),
            label = { Text("Usuario") }, singleLine = true)
        OutlinedTextField(estado.clave, vm::cambiarClave, Modifier.fillMaxWidth(),
            label = { Text("Clave") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation())
        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = vm::ingresar, enabled = !estado.enviando, modifier = Modifier.fillMaxWidth()) {
            if (estado.enviando) CircularProgressIndicator(Modifier.padding(2.dp)) else Text("Ingresar")
        }
    }
}
