package pe.upeu.vetandina.datos.red

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.serialization.json.Json
import pe.upeu.vetandina.dominio.AlmacenSesion

/** Tarea 1: el motor depende de la plataforma. Android lo resuelve con actual (OkHttp). */
expect fun motorHttp(): HttpClientEngine

/** Tarea 1: la dirección base vive en UN solo lugar. 10.0.2.2 = la PC vista desde el emulador. */
const val URL_BASE = "http://10.0.2.2:8080/"

/**
 * Tarea 1: el cliente HTTP de toda la app. Se crea UNA sola vez (en Dependencias)
 * y todas las llamadas lo reutilizan. El motor llega por parámetro para poder
 * probarlo con MockEngine.
 */
class ClienteHttp(
    private val almacen: AlmacenSesion,
    motor: HttpClientEngine = motorHttp(),
) {
    // Tarea 3: avisa a la interfaz que el servicio respondió 401 (sesión vencida).
    private val _sesionExpirada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesionExpirada: SharedFlow<Unit> = _sesionExpirada

    // Tarea 3: la cabecera Authorization se añade AQUÍ, en un solo punto.
    // Lee el token en cada petición, así el login nuevo se usa de inmediato.
    private val tokenBearer = createClientPlugin("TokenBearer") {
        onRequest { peticion, _ ->
            almacen.leer()?.let { peticion.headers[HttpHeaders.Authorization] = "Bearer ${it.token}" }
        }
    }

    val http = HttpClient(motor) {
        install(ContentNegotiation) {
            // ignoreUnknownKeys: si el servicio agrega campos nuevos, la app no se rompe.
            json(Json { ignoreUnknownKeys = true })
        }
        defaultRequest { url(URL_BASE) }   // cada llamada solo escribe la ruta: "api/citas"
        install(tokenBearer)
        HttpResponseValidator {
            validateResponse { respuesta ->
                // Tarea 3: un 401 fuera del login = token vencido o inválido.
                // Se borra el token y se avisa para volver al inicio de sesión.
                val esLogin = respuesta.call.request.url.encodedPath.endsWith("auth/login")
                if (respuesta.status == HttpStatusCode.Unauthorized && !esLogin) {
                    almacen.borrar()
                    _sesionExpirada.tryEmit(Unit)
                }
            }
        }
    }
}
