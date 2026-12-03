package com.example.aplicacion_tecnica.data.local

import android.content.ContentValues
import com.example.aplicacion_tecnica.data.model.Usuario

/** Acceso a los datos del usuario autenticado en SQLite. */
class UsuarioDao(private val helper: BaseDatosHelper) {

    fun guardar(usuario: Usuario) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(BaseDatosHelper.TABLA_USUARIO, null, null)
            val valores = ContentValues().apply {
                put(BaseDatosHelper.COL_USUARIO, usuario.usuario)
                put(BaseDatosHelper.COL_IDENTIFICACION, usuario.identificacion)
                put(BaseDatosHelper.COL_NOMBRE, usuario.nombre)
            }
            db.insertOrThrow(BaseDatosHelper.TABLA_USUARIO, null, valores)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun eliminar() {
        val db = helper.writableDatabase
        try {
            db.delete(BaseDatosHelper.TABLA_USUARIO, null, null)
        } finally {
            db.close()
        }
    }

    fun obtener(): Usuario? {
        val db = helper.readableDatabase
        return db.query(BaseDatosHelper.TABLA_USUARIO, null, null, null, null, null, null).use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            Usuario(
                usuario = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_USUARIO)),
                identificacion = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_IDENTIFICACION)),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_NOMBRE))
            )
        }
    }
}
