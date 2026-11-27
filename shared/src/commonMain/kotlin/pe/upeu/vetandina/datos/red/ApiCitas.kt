package pe.upeu.vetandina.datos.red

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import pe.upeu.vetandina.datos.red.dto.CitaDto
import pe.upeu.vetandina.datos.red.dto.ErrorDto
import pe.upeu.vetandina.datos.red.dto.LoginDto
import pe.upeu.vetandina.datos.red.dto.NuevaCitaDto
import pe.upeu.vetandina.datos.red.dto.PaginaCitasDto
import pe.upeu.vetandina.datos.red.dto.TokenDto

/** Los fallos que la app sabe distinguir. Clase sellada: el `when` obliga a tratarlos todos. */
sealed interface ErrorApi {
    data class Validacion(val campo: String, val mensaje: String) : ErrorApi  // 400 con "campo"
    data class NoAutenticado(val mensaje: String) : ErrorApi   // 401
    data class SinPermiso(val mensaje: String) : ErrorApi      // 403: el rol no alcanza
    data class Servicio(val mensaje: String) : ErrorApi        // otro código de error
    data object SinConexion : ErrorApi                         // no hubo respuesta (red caída)
}

/** Resultado de una llamada: o llegó el dato, o llegó un ErrorApi. */
sealed interface Resultado<out T> {
    data class Exito<T>(val dato: T) : Resultado<T>
    data class Fallo(val error: ErrorApi) : Resultado<Nothing>
}

/** Las rutas del servicio. Usa el cliente único: no crea uno por petición. */
class ApiCitas(private val http: HttpClient) {

    /** Tarea 3: POST /auth/login con usuario y clave; devuelve token y rol. */
    suspend fun login(usuario: String, clave: String): Resultado<TokenDto> =
        llamar {
            http.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginDto(usuario, clave))
            }
        }

    /** GET /api/citas?fecha=YYYY-MM-DD. Sin fecha, el servicio devuelve las de hoy. */
    suspend fun listar(fecha: String? = null): Resultado<PaginaCitasDto> =
        llamar { http.get("api/citas") { fecha?.let { parameter("fecha", it) } } }

    /** Tarea 4: POST /api/citas. 400 si la fecha ya pasó (RN-03). */
    suspend fun crear(cita: NuevaCitaDto): Resultado<CitaDto> =
        llamar {
            http.post("api/citas") {
                contentType(ContentType.Application.Json)
                setBody(cita)
            }
        }

    /** Tarea 4: PUT /api/citas/{id}/atender. 403 si el rol no tiene CITA_ATENDER. */
    suspend fun atender(id: Long): Resultado<CitaDto> =
        llamar { http.put("api/citas/$id/atender") }

    /**
     * La traducción de respuestas está en UN lugar: código 2xx → Exito con el cuerpo;
     * código de error → su ErrorApi; excepción de red → SinConexion.
     */
    private suspend inline fun <reified T> llamar(peticion: () -> HttpResponse): Resultado<T> =
        try {
            val respuesta = peticion()
            if (respuesta.status.isSuccess()) Resultado.Exito(respuesta.body<T>())
            else Resultado.Fallo(traducir(respuesta))
        } catch (e: CancellationException) {
            throw e                                    // no se tragan las cancelaciones de corrutinas
        } catch (e: IOException) {
            Resultado.Fallo(ErrorApi.SinConexion)
        } catch (e: Exception) {
            Resultado.Fallo(ErrorApi.Servicio("Respuesta inesperada del servicio"))
        }

    private suspend fun traducir(respuesta: HttpResponse): ErrorApi {
        val cuerpo = runCatching { respuesta.body<ErrorDto>() }.getOrNull()
        val mensaje = cuerpo?.mensaje?.ifBlank { null } ?: "El servicio respondió ${respuesta.status.value}"
        return when (respuesta.status) {
            HttpStatusCode.BadRequest ->
                cuerpo?.campo?.let { ErrorApi.Validacion(it, mensaje) } ?: ErrorApi.Servicio(mensaje)
            HttpStatusCode.Unauthorized -> ErrorApi.NoAutenticado(mensaje)
            HttpStatusCode.Forbidden -> ErrorApi.SinPermiso(mensaje)
            else -> ErrorApi.Servicio(mensaje)
        }
    }
}
