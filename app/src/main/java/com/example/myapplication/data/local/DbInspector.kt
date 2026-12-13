package com.example.myapplication.data.local

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Contenido de una tabla listo para mostrarse. Todo es texto. */
data class TableData(
    val name: String,
    val columns: List<String>,
    val rows: List<List<String>>,
    val totalRows: Int
)

/** Lee la base de datos SQLite sin conocer su esquema. Solo lectura. */
object DbInspector {

    private const val MAX_ROWS = 200

    // Columnas cuyo contenido no se muestra (contraseñas / hashes)
    private val sensitiveHints = listOf("pass", "clave", "contrasena", "contraseña", "hash", "salt")

    // Columnas de fecha guardadas como INTEGER (epoch en milisegundos)
    private val dateColumns = setOf("last_update", "event_start", "event_end", "last_contact")

    /** Nombres de tabla -> cantidad de filas, ordenados por nombre. */
    fun listTablesWithCount(db: SQLiteDatabase): Map<String, Int> {
        val result = LinkedHashMap<String, Int>()
        listTables(db).forEach { result[it] = countRows(db, it) }
        return result
    }

    fun listTables(db: SQLiteDatabase): List<String> {
        val tables = mutableListOf<String>()
        db.rawQuery(
            "SELECT name FROM sqlite_master " +
                    "WHERE type = 'table' " +
                    "AND name NOT LIKE 'sqlite_%' " +
                    "AND name != 'android_metadata' " +
                    "ORDER BY name",
            null
        ).use { c -> while (c.moveToNext()) tables.add(c.getString(0)) }
        return tables
    }

    private fun quote(table: String) = "\"" + table.replace("\"", "\"\"") + "\""

    private fun countRows(db: SQLiteDatabase, table: String): Int =
        db.rawQuery("SELECT COUNT(*) FROM ${quote(table)}", null)
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }

    fun readTable(db: SQLiteDatabase, table: String, limit: Int = MAX_ROWS): TableData {
        // Evita inyección SQL: solo se aceptan nombres que existan realmente en la base.
        require(table in listTables(db)) { "Tabla no válida: $table" }
        val total = countRows(db, table)
        val fmt = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())

        db.rawQuery("SELECT * FROM ${quote(table)} LIMIT $limit", null).use { c ->
            val columns = c.columnNames.toList()
            val hidden = columns.map { col -> sensitiveHints.any { col.lowercase().contains(it) } }
            val isDate = columns.map { isDateColumn(it) }
            val rows = mutableListOf<List<String>>()
            while (c.moveToNext()) {
                rows.add(columns.indices.map { i ->
                    when {
                        hidden[i] -> "••••••"
                        c.getType(i) == Cursor.FIELD_TYPE_NULL -> "NULL"
                        c.getType(i) == Cursor.FIELD_TYPE_BLOB -> "[BLOB]"
                        isDate[i] -> formatDate(c.getString(i), fmt)
                        else -> c.getString(i)
                    }
                })
            }
            return TableData(table, columns, rows, total)
        }
    }

    private fun isDateColumn(column: String): Boolean {
        val c = column.lowercase()
        return "date" in c || "fecha" in c || c in dateColumns
    }

    /** Si el valor parece epoch en milisegundos lo formatea; si no, lo deja tal cual. */
    private fun formatDate(raw: String, fmt: SimpleDateFormat): String {
        val millis = raw.toLongOrNull() ?: return raw
        return if (millis > 100_000_000_000L) fmt.format(Date(millis)) else raw
    }
}
