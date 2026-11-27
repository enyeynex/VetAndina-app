package pe.upeu.vetandina.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pe.upeu.vetandina.datos.RepositorioCitas
import pe.upeu.vetandina.datos.local.horaActual
import pe.upeu.vetandina.datos.red.ErrorApi
import pe.upeu.vetandina.datos.red.Resultado
import pe.upeu.vetandina.dominio.Cita

/** Tarea 5: cómo terminó el último intento de traer la lista del servicio. */
private sealed interface Sync {
    data object EnCurso : Sync
    data class Lista(val hora: String) : Sync
    data class Fallida(val error: ErrorApi) : Sync
}

/** Tarea 2: expone un flujo observable (StateFlow) y la pantalla reacciona a él. */
class CitasViewModel(private val repositorio: RepositorioCitas) : ViewModel() {

    private val sync = MutableStateFlow<Sync>(Sync.EnCurso)

    /**
     * Tarea 5: la pantalla se alimenta de la BASE LOCAL (citasDeHoy es un Flow de SQLDelight).
     * Se combina con el estado de la sincronización para decidir qué mostrar.
     */
    val estado: StateFlow<UiState> =
        combine(repositorio.citasDeHoy(), sync, ::calcularEstado)
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Cargando)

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

    /** Tarea 5: intenta actualizar contra el servicio. Lo guardado se sigue viendo mientras tanto. */
    fun cargar() {
        viewModelScope.launch {
            sync.value = Sync.EnCurso
            sync.value = when (val r = repositorio.sincronizar()) {
                is Resultado.Exito -> Sync.Lista(horaActual())
                is Resultado.Fallo -> Sync.Fallida(r.error)
            }
        }
    }

    private fun calcularEstado(citas: List<Cita>, s: Sync): UiState =
        if (citas.isNotEmpty()) when (s) {
            is Sync.Lista -> UiState.Exito(citas, datosLocales = false, nota = "Sincronizado ${s.hora}")
            is Sync.Fallida -> UiState.Exito(citas, datosLocales = true, nota = "Datos locales · sin conexión")
            Sync.EnCurso -> UiState.Exito(citas, datosLocales = true, nota = "Datos locales · actualizando…")
        } else when (s) {
            Sync.EnCurso -> UiState.Cargando                // se ve ANTES de que lleguen los datos
            is Sync.Lista -> UiState.Vacia                  // el servicio respondió: no hay citas
            is Sync.Fallida -> UiState.Error(s.error.mensaje())
        }
}
