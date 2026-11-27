package pe.upeu.vetandina.datos

import pe.upeu.vetandina.datos.red.ApiCitas
import pe.upeu.vetandina.datos.red.Resultado
import pe.upeu.vetandina.datos.red.dto.aDominio
import pe.upeu.vetandina.dominio.Cita

/** Única puerta de la UI hacia los datos. */
class RepositorioCitas(private val api: ApiCitas) {

    /** Citas de hoy convertidas a modelo de dominio. */
    suspend fun citasDeHoy(): Resultado<List<Cita>> =
        when (val r = api.listar()) {
            is Resultado.Exito -> Resultado.Exito(r.dato.contenido.map { it.aDominio() })
            is Resultado.Fallo -> r
        }
}
