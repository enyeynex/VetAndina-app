package pe.upeu.vetandina.datos.local

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import pe.upeu.vetandina.baseEnMemoria
import pe.upeu.vetandina.dominio.Cita
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tarea 5: sincronizar dos veces no duplica filas. */
class CitaDaoTest {

    private val nuez = Cita(41, "Nuez", "GATO", "Rosa Mamani", "2026-11-27T09:30", "Vacuna anual", "PROGRAMADA")
    private val toby = Cita(42, "Toby", "PERRO", "Luis Quispe", "2026-11-27T10:00", "Control", "PROGRAMADA")

    @Test
    fun sincronizar_dos_veces_no_duplica() = runTest {
        val dao = CitaDao(baseEnMemoria())
        dao.reemplazarDia("2026-11-27", listOf(nuez, toby))
        dao.reemplazarDia("2026-11-27", listOf(nuez, toby))      // misma respuesta otra vez
        assertEquals(2, dao.observarDia("2026-11-27").first().size)
    }

    @Test
    fun la_respuesta_nueva_reemplaza_a_la_anterior() = runTest {
        val dao = CitaDao(baseEnMemoria())
        dao.reemplazarDia("2026-11-27", listOf(nuez, toby))
        dao.reemplazarDia("2026-11-27", listOf(nuez.copy(estado = "ATENDIDA")))  // Toby se canceló
        val citas = dao.observarDia("2026-11-27").first()
        assertEquals(listOf("ATENDIDA"), citas.map { it.estado })
    }
}
