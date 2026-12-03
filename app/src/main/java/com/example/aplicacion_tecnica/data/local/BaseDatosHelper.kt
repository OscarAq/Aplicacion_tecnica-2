package com.example.aplicacion_tecnica.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Helper de la base de datos SQLite local de la aplicación
 * (Capa de Datos, punto 2 de la prueba).
 *
 * Se usa [SQLiteOpenHelper] directamente (en lugar de Room) para que en la
 * sustentación sea evidente cómo se crea y maneja la base de datos SQLite:
 * se ven las sentencias CREATE TABLE y el ciclo de vida de la BD.
 *
 * Crea dos tablas:
 *  - usuario: guarda el usuario autenticado (Usuario, Identificacion, Nombre).
 *  - tabla_esquema: guarda las tablas que devuelve el servicio ObtenerEsquema.
 */
class BaseDatosHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        /** Nombre del archivo de base de datos SQLite. */
        private const val NOMBRE_BD = "aplicacion_tecnica.db"

        /** Versión del esquema de la base de datos local. */
        private const val VERSION_BD = 1

        // --- Tabla de usuario autenticado ---
        const val TABLA_USUARIO = "usuario"
        const val COL_USUARIO = "usuario"
        const val COL_IDENTIFICACION = "identificacion"
        const val COL_NOMBRE = "nombre"

        // --- Tabla del esquema (tablas que devuelve la API) ---
        const val TABLA_ESQUEMA = "tabla_esquema"
        const val COL_NOMBRE_TABLA = "nombre_tabla"
        const val COL_PK = "pk"
        const val COL_NUMERO_CAMPOS = "numero_campos"
        const val COL_QUERY_CREACION = "query_creacion"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA_USUARIO (
                $COL_USUARIO TEXT,
                $COL_IDENTIFICACION TEXT,
                $COL_NOMBRE TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLA_ESQUEMA (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOMBRE_TABLA TEXT,
                $COL_PK TEXT,
                $COL_NUMERO_CAMPOS INTEGER,
                $COL_QUERY_CREACION TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIO")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_ESQUEMA")
        onCreate(db)
    }
}
