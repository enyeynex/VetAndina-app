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
import pe.upeu.vetandina.datos.RepositorioCitas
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

@OptIn(ExperimentalCoroutinesApi::class)
class CitasViewModelTest {

    @BeforeTest fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun despues() = Dispatchers.resetMain()

    private fun vm(motor: MockEngine) = CitasViewModel(RepositorioCitas(ApiCitas(ClienteHttp(AlmacenFalso(), motor).http)))

    /** Espera a que la carga termine (el motor responde en otro hilo). */
    private suspend fun CitasViewModel.terminado() = estado.first { it != UiState.Cargando }

    @Test
    fun con_citas_queda_en_Exito() = runTest {
        val vm = vm(servicioFalso { json(UNA_CITA) })
        vm.cargar()
        assertEquals("Nuez", assertIs<UiState.Exito>(vm.terminado()).citas.single().mascota)
    }

    @Test
    fun lista_vacia_tiene_su_propio_estado() = runTest {
        val vm = vm(servicioFalso { json(SIN_CITAS) })
        vm.cargar()
        assertEquals(UiState.Vacia, vm.terminado())
    }

    @Test
    fun sin_red_muestra_un_mensaje_legible() = runTest {
        val vm = vm(servicioFalso { throw IOException("java.net.ConnectException") })
        vm.cargar()
        val error = assertIs<UiState.Error>(vm.terminado())
        assertEquals("No hay conexión con el servicio. Revisa tu internet.", error.mensaje)
    }
}
