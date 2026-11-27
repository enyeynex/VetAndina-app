package pe.upeu.vetandina.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.upeu.vetandina.Dependencias

/** Raíz de la interfaz: recibe las dependencias únicas y crea los ViewModel. */
@Composable
fun App(dep: Dependencias) {
    MaterialTheme {
        CitasPantalla(viewModel { CitasViewModel(dep.repositorio) })
    }
}
