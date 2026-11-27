package pe.upeu.vetandina.datos.red

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ApiCitasTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun listar_lee_fecha_hora_e_ignora_campos_nuevos() = runTest {
        val motor = MockEngine { peticion ->
            assertEquals("http://10.0.2.2:8080/api/citas?fecha=2026-11-27", peticion.url.toString())
            respond(
                """{ "contenido": [ { "id": 41, "mascota": "Nuez", "especie": "GATO",
                     "duenio": "Rosa Mamani", "fecha_hora": "2026-11-27T09:30",
                     "motivo": "Vacuna anual", "estado": "PROGRAMADA", "sala": "B" } ],
                     "pagina": 1, "total": 12 }""",
                HttpStatusCode.OK, jsonHeaders,
            )
        }
        val api = ApiCitas(ClienteHttp(motor).http)

        val pagina = api.listar("2026-11-27")

        assertEquals(12, pagina.total)
        assertEquals("2026-11-27T09:30", pagina.contenido.single().fechaHora)
    }
}
