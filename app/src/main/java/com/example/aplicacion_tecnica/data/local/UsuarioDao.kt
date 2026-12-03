package com.example.aplicacion_tecnica.data.local

import android.content.ContentValues
import com.example.aplicacion_tecnica.data.model.Usuario

/**
 * DAO (Data Access Object) de la tabla de usuario.
 *
 * Responsabilidad única: operaciones de lectura/escritura sobre la tabla
 * de usuario en SQLite. Separa el acceso a datos del resto de la app
 * (principios SOLID).
 */
class UsuarioDao(private val helper: BaseDatosHelper) {

    fun guardar(usuario: Usuario) {
        val db = helper.writableDatabase
        try {
            db.delete(BaseDatosHelper.TABLA_USUARIO, null, null)
            val valores = ContentValues().apply {
                put(BaseDatosHelper.COL_USUARIO, usuario.usuario)
                put(BaseDatosHelper.COL_IDENTIFICACION, usuario.identificacion)
                put(BaseDatosHelper.COL_NOMBRE, usuario.nombre)
            }
            db.insert(BaseDatosHelper.TABLA_USUARIO, null, valores)
        } finally {
            db.close()
        }
    }

    fun obtener(): Usuario? {
        val db = helper.readableDatabase
        var usuario: Usuario? = null
        val cursor = db.query(BaseDatosHelper.TABLA_USUARIO, null, null, null, null, null, null)
        try {
            if (cursor.moveToFirst()) {
                usuario = Usuario(
                    usuario = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_USUARIO)),
                    identificacion = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_IDENTIFICACION)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(BaseDatosHelper.COL_NOMBRE))
                )
            }
        } finally {
            cursor.close()
            db.close()
        }
        return usuario
    }
}
