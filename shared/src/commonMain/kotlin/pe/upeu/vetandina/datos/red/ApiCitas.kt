package pe.upeu.vetandina.datos.red

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import pe.upeu.vetandina.datos.red.dto.PaginaCitasDto

/** Las rutas del servicio. Usa el cliente único: no crea uno por petición. */
class ApiCitas(private val http: HttpClient) {

    /** GET /api/citas?fecha=YYYY-MM-DD. Sin fecha, el servicio devuelve las de hoy. */
    suspend fun listar(fecha: String? = null): PaginaCitasDto =
        http.get("api/citas") { fecha?.let { parameter("fecha", it) } }.body()
}
