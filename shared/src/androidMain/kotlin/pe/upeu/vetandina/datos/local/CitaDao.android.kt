package pe.upeu.vetandina.datos.local

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import pe.upeu.vetandina.db.VetDb

actual fun hoy(): String = LocalDate.now().toString()
actual fun horaActual(): String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

/** Tarea 5: la base SQLite del teléfono (archivo vetandina.db). Se crea una vez en VetApp. */
fun baseAndroid(contexto: Context): VetDb =
    VetDb(AndroidSqliteDriver(VetDb.Schema, contexto, "vetandina.db"))
