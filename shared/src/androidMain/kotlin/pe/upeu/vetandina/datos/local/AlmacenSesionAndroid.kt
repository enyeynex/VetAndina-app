@file:Suppress("DEPRECATION") // security-crypto está marcado obsoleto, pero es el almacenamiento seguro del curso

package pe.upeu.vetandina.datos.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import pe.upeu.vetandina.dominio.AlmacenSesion
import pe.upeu.vetandina.dominio.Sesion

/**
 * Tarea 3: el token se guarda CIFRADO. La clave maestra vive en el Android
 * Keystore; las preferencias guardan clave y valor cifrados (AES-256).
 */
class AlmacenSesionAndroid(contexto: Context) : AlmacenSesion {

    private val preferencias = EncryptedSharedPreferences.create(
        contexto,
        "sesion_cifrada",
        MasterKey.Builder(contexto).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    override fun guardar(sesion: Sesion) {
        preferencias.edit().putString("token", sesion.token).putString("rol", sesion.rol).apply()
    }

    override fun leer(): Sesion? {
        val token = preferencias.getString("token", null) ?: return null
        return Sesion(token, preferencias.getString("rol", "") ?: "")
    }

    override fun borrar() {
        preferencias.edit().clear().apply()
    }
}
