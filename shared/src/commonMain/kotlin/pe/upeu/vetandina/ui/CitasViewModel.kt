package pe.upeu.vetandina.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.vetandina.datos.RepositorioCitas
import pe.upeu.vetandina.datos.red.ErrorApi
import pe.upeu.vetandina.datos.red.Resultado

/** Tarea 2: expone un flujo observable (StateFlow) y la pantalla reacciona a él. */
class CitasViewModel(private val repositorio: RepositorioCitas) : ViewModel() {

    private val _estado = MutableStateFlow<UiState>(UiState.Cargando)
    val estado: StateFlow<UiState> = _estado.asStateFlow()

    // Tarea 4: el formulario y los avisos (403, éxito, red) tienen su propio estado.
    private val _formulario = MutableStateFlow(FormularioCita())
    val formulario: StateFlow<FormularioCita> = _formulario.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    fun cambiarFormulario(nuevo: FormularioCita) {
        _formulario.value = nuevo.copy(errores = emptyMap())
    }

    fun cerrarAviso() { _aviso.value = null }

    /** Tarea 4: envía la cita; si sale bien, limpia el formulario y vuelve a pedir la lista. */
    fun registrar() {
        val datos = _formulario.value
        viewModelScope.launch {
            _formulario.value = datos.copy(enviando = true, errores = emptyMap())
            when (val r = repositorio.registrar(datos.aNuevaCita())) {
                is Resultado.Exito -> {
                    _formulario.value = FormularioCita()
                    _aviso.value = "Cita de ${r.dato.mascota} registrada"
                    cargar()
                }
                is Resultado.Fallo -> when (val e = r.error) {
                    // 400: el mensaje va JUNTO al campo que lo originó.
                    is ErrorApi.Validacion -> _formulario.value = datos.copy(errores = mapOf(e.campo to e.mensaje))
                    // 403 o red: aviso general; la sesión NO se cierra.
                    else -> { _formulario.value = datos; _aviso.value = e.mensaje() }
                }
            }
        }
    }

    /** Tarea 4: con el rol RECEPCION el servicio responde 403 y se informa sin cerrar la sesión. */
    fun atender(id: Long) {
        viewModelScope.launch {
            when (val r = repositorio.atender(id)) {
                is Resultado.Exito -> { _aviso.value = "Cita de ${r.dato.mascota} atendida"; cargar() }
                is Resultado.Fallo -> _aviso.value = r.error.mensaje()
            }
        }
    }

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
