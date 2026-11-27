package pe.upeu.vetandina.datos.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pe.upeu.vetandina.db.VetDb
import pe.upeu.vetandina.dominio.Cita
import pe.upeu.vetandina.db.Cita as CitaFila

/** Tarea 5: fecha y hora del equipo. Cada plataforma la da con actual (Android: java.time). */
expect fun hoy(): String          // "2026-11-27"
expect fun horaActual(): String   // "09:45"

/** Tarea 5: acceso a la base local (SQLDelight). La pantalla se alimenta de aquí. */
class CitaDao(private val db: VetDb) {

    /** Flujo que se vuelve a emitir solo cada vez que cambia la tabla. */
    fun observarDia(dia: String): Flow<List<Cita>> =
        db.citaQueries.porDia(dia).asFlow()
            .mapToList(Dispatchers.IO)
            .map { filas -> filas.map { it.aDominio() } }

    /**
     * Reemplaza la lista del día con lo que respondió el servicio.
     * En UNA transacción: borra el día y vuelve a insertar → nunca hay filas duplicadas
     * y la pantalla no ve la tabla a medio actualizar.
     */
    fun reemplazarDia(dia: String, citas: List<Cita>) {
        db.transaction {
            db.citaQueries.borrarDia(dia)
            citas.forEach { c ->
                db.citaQueries.guardar(
                    CitaFila(c.id, c.mascota, c.especie, c.duenio, c.fechaHora, c.motivo, c.estado, dia)
                )
            }
        }
    }
}

private fun CitaFila.aDominio() = Cita(id, mascota, especie, duenio, fecha_hora, motivo, estado)
