package pe.upeu.vetandina.datos

import kotlinx.coroutines.flow.Flow
import pe.upeu.vetandina.datos.local.CitaDao
import pe.upeu.vetandina.datos.local.hoy
import pe.upeu.vetandina.datos.red.ApiCitas
import pe.upeu.vetandina.datos.red.Resultado
import pe.upeu.vetandina.datos.red.dto.aDominio
import pe.upeu.vetandina.datos.red.dto.aDto
import pe.upeu.vetandina.dominio.Cita
import pe.upeu.vetandina.dominio.NuevaCita

/**
 * Única puerta de la UI hacia los datos.
 * Tarea 5 (offline-first): la pantalla LEE de la base local; la red solo la actualiza.
 */
class RepositorioCitas(
    private val api: ApiCitas,
    private val dao: CitaDao,
) {
    /** Tarea 5: las citas de hoy desde la base local (sigue funcionando en modo avión). */
    fun citasDeHoy(): Flow<List<Cita>> = dao.observarDia(hoy())

    /**
     * Tarea 5: pide la lista al servicio y, si responde, reemplaza lo guardado.
     * Si falla (sin red, 401...), lo guardado queda intacto y se devuelve el error.
     */
    suspend fun sincronizar(): Resultado<Unit> {
        val dia = hoy()
        return when (val r = api.listar(dia)) {
            is Resultado.Exito -> {
                dao.reemplazarDia(dia, r.dato.contenido.map { it.aDominio() })
                Resultado.Exito(Unit)
            }
            is Resultado.Fallo -> r
        }
    }

    /** Tarea 4: registra la cita. El error (400, 403, red) sube tal cual a la interfaz. */
    suspend fun registrar(cita: NuevaCita): Resultado<Cita> =
        when (val r = api.crear(cita.aDto())) {
            is Resultado.Exito -> Resultado.Exito(r.dato.aDominio())
            is Resultado.Fallo -> r
        }

    /** Tarea 4: marca la cita como atendida (403 para RECEPCION). */
    suspend fun atender(id: Long): Resultado<Cita> =
        when (val r = api.atender(id)) {
            is Resultado.Exito -> Resultado.Exito(r.dato.aDominio())
            is Resultado.Fallo -> r
        }
}
