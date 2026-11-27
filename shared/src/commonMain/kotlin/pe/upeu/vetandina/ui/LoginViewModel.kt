package pe.upeu.vetandina.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.upeu.vetandina.datos.red.ApiCitas
import pe.upeu.vetandina.datos.red.ErrorApi
import pe.upeu.vetandina.datos.red.Resultado
import pe.upeu.vetandina.dominio.AlmacenSesion
import pe.upeu.vetandina.dominio.Sesion

data class LoginEstado(
    val usuario: String = "recepcion",
    val clave: String = "",
    val enviando: Boolean = false,
    val error: String? = null,
    val ingreso: Boolean = false,      // true cuando el token ya quedó guardado
)

/** Tarea 3: envía las credenciales, lee el token y lo guarda cifrado. */
class LoginViewModel(
    private val api: ApiCitas,
    private val almacen: AlmacenSesion,
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginEstado())
    val estado: StateFlow<LoginEstado> = _estado.asStateFlow()

    fun cambiarUsuario(valor: String) { _estado.value = _estado.value.copy(usuario = valor, error = null) }
    fun cambiarClave(valor: String) { _estado.value = _estado.value.copy(clave = valor, error = null) }

    fun ingresar() {
        val actual = _estado.value
        viewModelScope.launch {
            _estado.value = actual.copy(enviando = true, error = null)
            _estado.value = when (val r = api.login(actual.usuario.trim(), actual.clave)) {
                is Resultado.Exito -> {
                    almacen.guardar(Sesion(r.dato.token, r.dato.rol))
                    actual.copy(clave = "", ingreso = true)
                }
                is Resultado.Fallo -> actual.copy(
                    error = if (r.error is ErrorApi.NoAutenticado) "Usuario o clave incorrectos"
                            else r.error.mensaje()
                )
            }
        }
    }

    /** Se llama al entrar a la lista, para que al volver al login empiece limpio. */
    fun reiniciar() { _estado.value = LoginEstado() }
}
