package pe.upeu.vetandina.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.vetandina.datos.RepositorioCitas
import pe.upeu.vetandina.datos.red.Resultado

/** Tarea 2: expone un flujo observable (StateFlow) y la pantalla reacciona a él. */
class CitasViewModel(private val repositorio: RepositorioCitas) : ViewModel() {

    private val _estado = MutableStateFlow<UiState>(UiState.Cargando)
    val estado: StateFlow<UiState> = _estado.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _estado.value = UiState.Cargando              // se ve ANTES de que lleguen los datos
            _estado.value = when (val r = repositorio.citasDeHoy()) {
                is Resultado.Exito ->
                    if (r.dato.isEmpty()) UiState.Vacia else UiState.Exito(r.dato)
                is Resultado.Fallo -> UiState.Error(r.error.mensaje())
            }
        }
    }
}
