package pe.upeu.vetandina

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import pe.upeu.vetandina.db.VetDb

actual fun baseEnMemoria(): VetDb {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    VetDb.Schema.create(driver)
    return VetDb(driver)
}
