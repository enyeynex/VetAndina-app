package pe.upeu.vetandina.ui

import pe.upeu.vetandina.datos.red.ErrorApi
import pe.upeu.vetandina.dominio.Cita
import pe.upeu.vetandina.dominio.NuevaCita

/**
 * Tarea 2: los estados de la pantalla en UNA clase sellada (no tres booleanos sueltos).
 * La pantalla solo puede estar en uno a la vez.
 */
sealed interface UiState {
    data object Cargando : UiState
    /**
     * Tarea 5: [datosLocales] = true si lo que se ve viene solo de la base del equipo
     * (sin conexión o aún sin sincronizar). [nota] lo dice en pantalla.
     */
    data class Exito(val citas: List<Cita>, val datosLocales: Boolean, val nota: String) : UiState
    data object Vacia : UiState                         // llegó bien, pero sin citas
    data class Error(val mensaje: String) : UiState
}

/** Mensaje legible para el usuario: nunca el nombre de la excepción. */
fun ErrorApi.mensaje(): String = when (this) {
    ErrorApi.SinConexion -> "No hay conexión con el servicio. Revisa tu internet."
    is ErrorApi.NoAutenticado -> "Tu sesión no es válida. Vuelve a iniciar sesión."
    is ErrorApi.Servicio -> mensaje
    is ErrorApi.Validacion -> mensaje
    is ErrorApi.SinPermiso -> "Tu rol no tiene permiso para esta acción ($mensaje). Tu sesión sigue abierta."
}

/**
 * Tarea 4: lo que el usuario escribe en el formulario y los errores por campo.
 * La clave de [errores] es el nombre del campo que devuelve el servicio ("fecha_hora").
 */
data class FormularioCita(
    val mascota: String = "",
    val especie: String = "PERRO",
    val duenio: String = "",
    val fechaHora: String = "",
    val motivo: String = "",
    val errores: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
) {
    fun aNuevaCita() = NuevaCita(mascota.trim(), especie.trim(), duenio.trim(), fechaHora.trim(), motivo.trim())
}
