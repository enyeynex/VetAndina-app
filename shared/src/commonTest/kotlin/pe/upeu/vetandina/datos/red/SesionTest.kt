package pe.upeu.vetandina.datos.red

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import pe.upeu.vetandina.AlmacenFalso
import pe.upeu.vetandina.UNA_CITA
import pe.upeu.vetandina.datos.red.dto.TokenDto
import pe.upeu.vetandina.dominio.Sesion
import pe.upeu.vetandina.json
import pe.upeu.vetandina.servicioFalso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Tarea 3: login, cabecera en un solo punto y 401 que limpia la sesión. */
class SesionTest {

    @Test
    fun login_envia_credenciales_y_lee_el_token() = runTest {
        val motor = servicioFalso { peticion ->
            assertEquals("/auth/login", peticion.url.encodedPath)
            assertNull(peticion.headers[HttpHeaders.Authorization])     // el login va sin token
            json("""{"token":"abc","rol":"RECEPCION","expiraEn":3600}""")
        }
        val r = ApiCitas(ClienteHttp(AlmacenFalso(), motor).http).login("recepcion", "Recepcion123")
        assertEquals("abc", assertIs<Resultado.Exito<TokenDto>>(r).dato.token)
    }

    @Test
    fun la_cabecera_Bearer_se_agrega_sola_cuando_hay_token() = runTest {
        var cabecera: String? = null
        val motor = servicioFalso { peticion -> cabecera = peticion.headers[HttpHeaders.Authorization]; json(UNA_CITA) }
        val almacen = AlmacenFalso(Sesion("abc", "RECEPCION"))
        ApiCitas(ClienteHttp(almacen, motor).http).listar()
        assertEquals("Bearer abc", cabecera)
    }

    @Test
    fun un_401_borra_el_token_y_avisa_sesion_expirada() = runTest {
        val motor = servicioFalso { json("""{"mensaje":"El token vencio"}""", HttpStatusCode.Unauthorized) }
        val almacen = AlmacenFalso(Sesion("viejo", "RECEPCION"))
        val cliente = ClienteHttp(almacen, motor)
        // UNDISPATCHED: empieza a escuchar el aviso ANTES de hacer la petición.
        val aviso = async(start = CoroutineStart.UNDISPATCHED) { cliente.sesionExpirada.first() }

        ApiCitas(cliente.http).listar()

        assertNull(almacen.leer())
        assertNotNull(aviso.await())
    }

    @Test
    fun clave_incorrecta_en_el_login_no_dispara_sesion_expirada() = runTest {
        val motor = servicioFalso { json("""{"mensaje":"Usuario o clave incorrectos"}""", HttpStatusCode.Unauthorized) }
        val almacen = AlmacenFalso(Sesion("otro", "RECEPCION"))
        val r = ApiCitas(ClienteHttp(almacen, motor).http).login("recepcion", "mala")
        assertIs<Resultado.Fallo>(r)
        assertNotNull(almacen.leer())
    }
}
