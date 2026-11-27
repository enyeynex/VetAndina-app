package pe.upeu.vetandina.datos.red

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

/** Tarea 1: en Android el motor es OkHttp. */
actual fun motorHttp(): HttpClientEngine = OkHttp.create()
