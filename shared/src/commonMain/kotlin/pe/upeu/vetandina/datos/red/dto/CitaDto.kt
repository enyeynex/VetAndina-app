package pe.upeu.vetandina.datos.red.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pe.upeu.vetandina.dominio.Cita
import pe.upeu.vetandina.dominio.NuevaCita

/** Tarea 1: una cita tal como viaja en el JSON del servicio. */
@Serializable
data class CitaDto(
    val id: Long,
    val mascota: String,
    val especie: String,
    val duenio: String,
    // En el JSON se llama "fecha_hora"; en Kotlin usamos camelCase.
    @SerialName("fecha_hora") val fechaHora: String,
    val motivo: String,
    val estado: String,
)

/** Respuesta de GET /api/citas: { "contenido": [...], "pagina": 1, "total": 12 } */
@Serializable
data class PaginaCitasDto(
    val contenido: List<CitaDto>,
    val pagina: Int,
    val total: Int,
)

/** Traducción del DTO (red) al modelo que usa la pantalla (dominio). */
fun CitaDto.aDominio() = Cita(id, mascota, especie, duenio, fechaHora, motivo, estado)

/** Cuerpo de los errores del servicio: el 400 trae "campo"; el 401 y el 403, solo "mensaje". */
@Serializable
data class ErrorDto(val mensaje: String = "", val campo: String? = null)

/** Tarea 3: cuerpo de POST /auth/login. */
@Serializable
data class LoginDto(val usuario: String, val clave: String)

/** Tarea 3: respuesta del login: { "token": "...", "rol": "RECEPCION", "expiraEn": 3600 } */
@Serializable
data class TokenDto(val token: String, val rol: String, val expiraEn: Long = 0)

/** Tarea 4: cuerpo de POST /api/citas (una cita sin id ni estado: los pone el servicio). */
@Serializable
data class NuevaCitaDto(
    val mascota: String,
    val especie: String,
    val duenio: String,
    @SerialName("fecha_hora") val fechaHora: String,
    val motivo: String,
)

fun NuevaCita.aDto() = NuevaCitaDto(mascota, especie, duenio, fechaHora, motivo)
