package pe.upeu.vetandina

import android.app.Application

/** La Application vive mientras viva el proceso: guarda las dependencias únicas. */
class VetApp : Application() {
    lateinit var dependencias: Dependencias
        private set

    override fun onCreate() {
        super.onCreate()
        dependencias = Dependencias()
    }
}
