package pe.upeu.vetandina.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.io.IOException
import pe.upeu.vetandina.AlmacenFalso
import pe.upeu.vetandina.SIN_CITAS
import pe.upeu.vetandina.UNA_CITA
import pe.upeu.vetandina.baseEnMemoria
import pe.upeu.vetandina.datos.RepositorioCitas
import pe.upeu.vetandina.datos.local.CitaDao
import pe.upeu.vetandina.datos.red.ApiCitas
import pe.upeu.vetandina.datos.red.ClienteHttp
import pe.upeu.vetandina.json
import pe.upeu.vetandina.servicioFalso
import io.ktor.client.engine.mock.MockEngine
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import io.ktor.http.HttpStatusCode

@OptIn(ExperimentalCoroutinesApi::class)
class CitasViewModelTest {

    @BeforeTest fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun despues() = Dispatchers.resetMain()

    private fun vm(motor: MockEngine, dao: CitaDao = CitaDao(baseEnMemoria())) =
        CitasViewModel(RepositorioCitas(ApiCitas(ClienteHttp(AlmacenFalso(), motor).http), dao))

    /** Espera a que la carga termine (el motor responde en otro hilo). */
    private suspend fun CitasViewModel.terminado() = estado.first { it != UiState.Cargando }

    @Test
    fun con_citas_queda_en_Exito() = runTest {
        val vm = vm(servicioFalso { json(UNA_CITA) })
        vm.cargar()
        val exito = assertIs<UiState.Exito>(vm.estado.first { it is UiState.Exito && !it.datosLocales })
        assertEquals("Nuez", exito.citas.single().mascota)
    }

    @Test
    fun lista_vacia_tiene_su_propio_estado() = runTest {
        val vm = vm(servicioFalso { json(SIN_CITAS) })
        vm.cargar()
        assertEquals(UiState.Vacia, vm.terminado())
    }

    @Test
    fun el_400_de_fecha_hora_queda_en_el_formulario() = runTest {
        val vm = vm(servicioFalso {
            json("""{"campo":"fecha_hora","mensaje":"La cita no puede programarse en el pasado"}""", HttpStatusCode.BadRequest)
        })
        vm.cambiarFormulario(FormularioCita("Toby", "PERRO", "Carla", "2020-01-01T10:00", "Vacuna"))
        vm.registrar()
        val f = vm.formulario.first { it.errores.isNotEmpty() }
        assertEquals("La cita no puede programarse en el pasado", f.errores["fecha_hora"])
        assertNull(vm.aviso.value)                  // no es un aviso genérico
    }

    @Test
    fun el_403_al_atender_se_informa_como_aviso() = runTest {
        val vm = vm(servicioFalso {
            json("""{"mensaje":"El rol no tiene el privilegio CITA_ATENDER"}""", HttpStatusCode.Forbidden)
        })
        vm.atender(41)
        val aviso = vm.aviso.first { it != null }!!
        assertTrue(aviso.startsWith("Tu rol no tiene permiso"))
    }

    @Test
    fun sin_red_muestra_un_mensaje_legible() = runTest {
        val vm = vm(servicioFalso { throw IOException("java.net.ConnectException") })
        vm.cargar()
        val error = assertIs<UiState.Error>(vm.terminado())
        assertEquals("No hay conexión con el servicio. Revisa tu internet.", error.mensaje)
    }

    @Test
    fun sin_red_se_ve_lo_guardado_marcado_como_local() = runTest {
        val dao = CitaDao(baseEnMemoria())
        // 1) Con red: se sincroniza y queda guardado.
        vm(servicioFalso { json(UNA_CITA) }, dao).also { it.cargar() }
            .estado.first { it is UiState.Exito && !it.datosLocales }
        // 2) Modo avión: otra pantalla, misma base, sin red.
        val sinRed = vm(servicioFalso { throw IOException("sin red") }, dao)
        sinRed.cargar()
        val exito = assertIs<UiState.Exito>(sinRed.estado.first { it is UiState.Exito && it.nota.contains("sin conexión") })
        assertEquals("Nuez", exito.citas.single().mascota)
        assertTrue(exito.datosLocales)
    }
}
