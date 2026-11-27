package pe.upeu.vetandina.dominio

/** La cita que usa la app. No sabe nada de JSON ni de SQL. */
data class Cita(
    val id: Long,
    val mascota: String,
    val especie: String,
    val duenio: String,
    val fechaHora: String,   // "2026-11-27T09:30"
    val motivo: String,
    val estado: String,      // PROGRAMADA o ATENDIDA
)

/** Tarea 4: los datos que el usuario llena para registrar una cita. */
data class NuevaCita(
    val mascota: String,
    val especie: String,
    val duenio: String,
    val fechaHora: String,   // "2026-11-28T10:00"
    val motivo: String,
)
