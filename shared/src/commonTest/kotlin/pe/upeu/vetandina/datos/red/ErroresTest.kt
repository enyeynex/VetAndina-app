package pe.upeu.vetandina.datos.red

import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import pe.upeu.vetandina.AlmacenFalso
import pe.upeu.vetandina.datos.red.dto.NuevaCitaDto
import pe.upeu.vetandina.dominio.Sesion
import pe.upeu.vetandina.json
import pe.upeu.vetandina.servicioFalso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Tarea 4: el 400, el 403 y la falta de red se distinguen entre sí. */
class ErroresTest {

    private val cita = NuevaCitaDto("Toby", "PERRO", "Carla", "2020-01-01T10:00", "Vacuna")

    @Test
    fun un_400_llega_con_el_campo_que_lo_origino() = runTest {
        val motor = servicioFalso {
            json("""{"campo":"fecha_hora","mensaje":"La cita no puede programarse en el pasado"}""", HttpStatusCode.BadRequest)
        }
        val r = ApiCitas(ClienteHttp(AlmacenFalso(), motor).http).crear(cita)
        assertEquals(
            Resultado.Fallo(ErrorApi.Validacion("fecha_hora", "La cita no puede programarse en el pasado")), r)
    }

    @Test
    fun un_403_es_SinPermiso_y_no_borra_la_sesion() = runTest {
        val motor = servicioFalso {
            json("""{"mensaje":"El rol no tiene el privilegio CITA_ATENDER"}""", HttpStatusCode.Forbidden)
        }
        val almacen = AlmacenFalso(Sesion("abc", "RECEPCION"))
        val r = ApiCitas(ClienteHttp(almacen, motor).http).atender(41)
        assertEquals(Resultado.Fallo(ErrorApi.SinPermiso("El rol no tiene el privilegio CITA_ATENDER")), r)
        assertNotNull(almacen.leer())            // la sesión sigue abierta
    }

    @Test
    fun el_cuerpo_de_la_cita_usa_fecha_hora() = runTest {
        var cuerpo = ""
        val motor = servicioFalso { peticion ->
            cuerpo = (peticion.body as io.ktor.http.content.TextContent).text
            json("""{"id":50,"mascota":"Toby","especie":"PERRO","duenio":"Carla","fecha_hora":"2030-01-01T10:00","motivo":"Vacuna","estado":"PROGRAMADA"}""", HttpStatusCode.Created)
        }
        ApiCitas(ClienteHttp(AlmacenFalso(), motor).http).crear(cita.copy(fechaHora = "2030-01-01T10:00"))
        assertEquals(true, cuerpo.contains("\"fecha_hora\":\"2030-01-01T10:00\""))
    }
}
