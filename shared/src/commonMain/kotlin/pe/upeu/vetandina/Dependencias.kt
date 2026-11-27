package pe.upeu.vetandina

import pe.upeu.vetandina.datos.RepositorioCitas
import pe.upeu.vetandina.datos.red.ApiCitas
import pe.upeu.vetandina.datos.red.ClienteHttp

/**
 * Se crea UNA vez por proceso (en VetApp). Aquí nace el único cliente HTTP
 * y las piezas que lo usan; las pantallas los reciben, no los crean.
 */
class Dependencias {
    val cliente = ClienteHttp()
    val api = ApiCitas(cliente.http)
    val repositorio = RepositorioCitas(api)
}
