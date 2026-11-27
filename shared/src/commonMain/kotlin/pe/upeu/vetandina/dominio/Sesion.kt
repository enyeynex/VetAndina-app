package pe.upeu.vetandina.dominio

/** Tarea 3: lo que devuelve el login y se guarda cifrado en el equipo. */
data class Sesion(val token: String, val rol: String)

/**
 * Dónde se guarda la sesión. En Android lo implementa AlmacenSesionAndroid
 * con EncryptedSharedPreferences (cifrado con una clave del Android Keystore).
 */
interface AlmacenSesion {
    fun guardar(sesion: Sesion)
    fun leer(): Sesion?
    fun borrar()
}
