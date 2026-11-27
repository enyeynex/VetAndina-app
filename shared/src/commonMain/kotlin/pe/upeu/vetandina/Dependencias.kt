package pe.upeu.vetandina

import pe.upeu.vetandina.datos.RepositorioCitas
import pe.upeu.vetandina.datos.red.ApiCitas
import pe.upeu.vetandina.datos.red.ClienteHttp
import pe.upeu.vetandina.dominio.AlmacenSesion

/**
 * Se crea UNA vez por proceso (en VetApp). Aquí nace el único cliente HTTP
 * y las piezas que lo usan; las pantallas los reciben, no los crean.
 */
class Dependencias(val almacen: AlmacenSesion) {
    val cliente = ClienteHttp(almacen)
    val api = ApiCitas(cliente.http)
    val repositorio = RepositorioCitas(api)
}
