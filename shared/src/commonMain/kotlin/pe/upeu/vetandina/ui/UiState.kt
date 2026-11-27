package pe.upeu.vetandina.ui

import pe.upeu.vetandina.datos.red.ErrorApi
import pe.upeu.vetandina.dominio.Cita

/**
 * Tarea 2: los estados de la pantalla en UNA clase sellada (no tres booleanos sueltos).
 * La pantalla solo puede estar en uno a la vez.
 */
sealed interface UiState {
    data object Cargando : UiState
    data class Exito(val citas: List<Cita>) : UiState
    data object Vacia : UiState                         // llegó bien, pero sin citas
    data class Error(val mensaje: String) : UiState
}

/** Mensaje legible para el usuario: nunca el nombre de la excepción. */
fun ErrorApi.mensaje(): String = when (this) {
    ErrorApi.SinConexion -> "No hay conexión con el servicio. Revisa tu internet."
    is ErrorApi.NoAutenticado -> "Tu sesión no es válida. Vuelve a iniciar sesión."
    is ErrorApi.Servicio -> mensaje
}
