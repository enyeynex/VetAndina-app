package pe.upeu.vetandina.datos.red

import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import pe.upeu.vetandina.AlmacenFalso
import pe.upeu.vetandina.UNA_CITA
import pe.upeu.vetandina.datos.red.dto.PaginaCitasDto
import pe.upeu.vetandina.json
import pe.upeu.vetandina.servicioFalso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ApiCitasTest {

    @Test
    fun listar_lee_fecha_hora_e_ignora_campos_nuevos() = runTest {
        val motor = servicioFalso { peticion ->
            assertEquals("http://10.0.2.2:8080/api/citas?fecha=2026-11-27", peticion.url.toString())
            json(UNA_CITA)
        }
        val r = ApiCitas(ClienteHttp(AlmacenFalso(), motor).http).listar("2026-11-27")

        val pagina = assertIs<Resultado.Exito<PaginaCitasDto>>(r).dato
        assertEquals(12, pagina.total)
        assertEquals("2026-11-27T09:30", pagina.contenido.single().fechaHora)
    }

    @Test
    fun sin_red_da_SinConexion() = runTest {
        val motor = servicioFalso { throw IOException("sin red") }
        val r = ApiCitas(ClienteHttp(AlmacenFalso(), motor).http).listar()
        assertEquals(Resultado.Fallo(ErrorApi.SinConexion), r)
    }

    @Test
    fun un_401_da_NoAutenticado_con_el_mensaje() = runTest {
        val motor = servicioFalso { json("""{"mensaje":"Debe iniciar sesion"}""", HttpStatusCode.Unauthorized) }
        val r = ApiCitas(ClienteHttp(AlmacenFalso(), motor).http).listar()
        assertEquals(Resultado.Fallo(ErrorApi.NoAutenticado("Debe iniciar sesion")), r)
    }
}
