package com.example.aplicacion_tecnica.data.local

import android.content.ContentValues
import com.example.aplicacion_tecnica.data.model.TablaEsquema

/** Acceso a las tablas descargadas del esquema remoto en SQLite. */
class EsquemaDao(private val helper: BaseDatosHelper) {

    fun guardarTodo(tablas: List<TablaEsquema>) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(BaseDatosHelper.TABLA_ESQUEMA, null, null)
            tablas.forEach { tabla ->
                val valores = ContentValues().apply {
                    put(BaseDatosHelper.COL_NOMBRE_TABLA, tabla.nombreTabla)
                    put(BaseDatosHelper.COL_PK, tabla.pk)
                    put(BaseDatosHelper.COL_NUMERO_CAMPOS, tabla.numeroCampos)
                    put(BaseDatosHelper.COL_QUERY_CREACION, tabla.queryCreacion)
                }
                db.insertOrThrow(BaseDatosHelper.TABLA_ESQUEMA, null, valores)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerTodo(): List<TablaEsquema> {
        val db = helper.readableDatabase
        val lista = mutableListOf<TablaEsquema>()
        db.query(
            BaseDatosHelper.TABLA_ESQUEMA,
            null,
            null,
            null,
            null,
            null,
            "${BaseDatosHelper.COL_NOMBRE_TABLA} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista += TablaEsquema(
                    nombreTabla = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_NOMBRE_TABLA)),
                    pk = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_PK)),
                    numeroCampos = cursor.getInt(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_NUMERO_CAMPOS)),
                    queryCreacion = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_QUERY_CREACION))
                )
            }
        }
        return lista
    }

    fun contar(): Int {
        val db = helper.readableDatabase
        db.rawQuery("SELECT COUNT(*) FROM ${BaseDatosHelper.TABLA_ESQUEMA}", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}
