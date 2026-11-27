package pe.upeu.vetandina.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.upeu.vetandina.Dependencias

/**
 * Raíz de la interfaz. Decide entre login y lista según haya token guardado.
 * Tarea 3: si el cliente avisa un 401, vuelve al login sin cerrar la app.
 */
@Composable
fun App(dep: Dependencias) {
    var conSesion by remember { mutableStateOf(dep.almacen.leer() != null) }
    LaunchedEffect(Unit) {
        dep.cliente.sesionExpirada.collect { conSesion = false }
    }

    MaterialTheme {
        if (conSesion) {
            CitasPantalla(
                vm = viewModel { CitasViewModel(dep.repositorio) },
                alSalir = { dep.almacen.borrar(); conSesion = false },
            )
        } else {
            LoginPantalla(
                vm = viewModel { LoginViewModel(dep.api, dep.almacen) },
                alIngresar = { conSesion = true },
            )
        }
    }
}
