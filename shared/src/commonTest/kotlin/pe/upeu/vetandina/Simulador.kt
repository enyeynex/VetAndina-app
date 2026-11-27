package pe.upeu.vetandina

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

/** Ayuda de pruebas: un servicio falso que responde lo que le indiquemos. */
fun servicioFalso(responder: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
    MockEngine { peticion -> responder(peticion) }

fun MockRequestHandleScope.json(cuerpo: String, estado: HttpStatusCode = HttpStatusCode.OK) =
    respond(cuerpo, estado, headersOf(HttpHeaders.ContentType, "application/json"))

const val UNA_CITA = """{ "contenido": [ { "id": 41, "mascota": "Nuez", "especie": "GATO",
    "duenio": "Rosa Mamani", "fecha_hora": "2026-11-27T09:30",
    "motivo": "Vacuna anual", "estado": "PROGRAMADA", "sala": "B" } ],
    "pagina": 1, "total": 12 }"""

const val SIN_CITAS = """{ "contenido": [], "pagina": 1, "total": 0 }"""

/** Almacén en memoria para las pruebas (en la app real es EncryptedSharedPreferences). */
class AlmacenFalso(var sesion: pe.upeu.vetandina.dominio.Sesion? = null) : pe.upeu.vetandina.dominio.AlmacenSesion {
    override fun guardar(sesion: pe.upeu.vetandina.dominio.Sesion) { this.sesion = sesion }
    override fun leer() = sesion
    override fun borrar() { sesion = null }
}

/** Base SQLite en memoria para las pruebas (cada plataforma la crea con actual). */
expect fun baseEnMemoria(): pe.upeu.vetandina.db.VetDb
