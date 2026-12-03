package com.example.aplicacion_tecnica.data.local

import android.content.ContentValues
import com.example.aplicacion_tecnica.data.model.TablaEsquema

/**
 * DAO de la tabla del esquema.
 *
 * Guarda y lee las tablas que devuelve el servicio ObtenerEsquema
 * (Capa de Datos, punto 2 de la prueba técnica).
 */
class EsquemaDao(private val helper: BaseDatosHelper) {

    fun guardarTodo(tablas: List<TablaEsquema>) {
        val db = helper.writableDatabase
        try {
            db.beginTransaction()
            db.delete(BaseDatosHelper.TABLA_ESQUEMA, null, null)
            for (tabla in tablas) {
                val valores = ContentValues().apply {
                    put(BaseDatosHelper.COL_NOMBRE_TABLA, tabla.nombreTabla)
                    put(BaseDatosHelper.COL_PK, tabla.pk)
                    put(BaseDatosHelper.COL_NUMERO_CAMPOS, tabla.numeroCampos)
                    put(BaseDatosHelper.COL_QUERY_CREACION, tabla.queryCreacion)
                }
                db.insert(BaseDatosHelper.TABLA_ESQUEMA, null, valores)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun obtenerTodo(): List<TablaEsquema> {
        val db = helper.readableDatabase
        val lista = mutableListOf<TablaEsquema>()
        val cursor = db.query(
            BaseDatosHelper.TABLA_ESQUEMA, null, null, null, null, null,
            "${BaseDatosHelper.COL_NOMBRE_TABLA} ASC"
        )
        try {
            while (cursor.moveToNext()) {
                lista.add(
                    TablaEsquema(
                        nombreTabla = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_NOMBRE_TABLA)),
                        pk = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_PK)),
                        numeroCampos = cursor.getInt(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_NUMERO_CAMPOS)),
                        queryCreacion = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_QUERY_CREACION))
                    )
                )
            }
        } finally {
            cursor.close()
            db.close()
        }
        return lista
    }

    fun contar(): Int {
        val db = helper.readableDatabase
        try {
            val cursor = db.rawQuery("SELECT COUNT(*) FROM ${BaseDatosHelper.TABLA_ESQUEMA}", null)
            cursor.use {
                return if (it.moveToFirst()) it.getInt(0) else 0
            }
        } finally {
            db.close()
        }
    }
}
