package pe.upeu.vetandina.datos.red

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Tarea 1: el motor depende de la plataforma. Android lo resuelve con actual (OkHttp). */
expect fun motorHttp(): HttpClientEngine

/** Tarea 1: la dirección base vive en UN solo lugar. 10.0.2.2 = la PC vista desde el emulador. */
const val URL_BASE = "http://10.0.2.2:8080/"

/**
 * Tarea 1: el cliente HTTP de toda la app. Se crea UNA sola vez (en Dependencias)
 * y todas las llamadas lo reutilizan. El motor llega por parámetro para poder
 * probarlo con MockEngine.
 */
class ClienteHttp(motor: HttpClientEngine = motorHttp()) {

    val http = HttpClient(motor) {
        install(ContentNegotiation) {
            // ignoreUnknownKeys: si el servicio agrega campos nuevos, la app no se rompe.
            json(Json { ignoreUnknownKeys = true })
        }
        defaultRequest { url(URL_BASE) }   // cada llamada solo escribe la ruta: "api/citas"
    }
}
