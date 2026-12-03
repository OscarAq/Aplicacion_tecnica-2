package com.example.aplicacion_tecnica.data.repository

import android.content.Context
import com.example.aplicacion_tecnica.BuildConfig
import com.example.aplicacion_tecnica.data.local.BaseDatosHelper
import com.example.aplicacion_tecnica.data.local.EsquemaDao
import com.example.aplicacion_tecnica.data.local.UsuarioDao
import com.example.aplicacion_tecnica.data.model.Localidad
import com.example.aplicacion_tecnica.data.model.Resultado
import com.example.aplicacion_tecnica.data.model.ResultadoVersion
import com.example.aplicacion_tecnica.data.model.TablaEsquema
import com.example.aplicacion_tecnica.data.model.Usuario
import com.example.aplicacion_tecnica.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Coordina el acceso a la API y al almacenamiento local. */
class AppRepository(context: Context) {

    private val api = ApiService()
    private val helper = BaseDatosHelper(context.applicationContext)
    private val usuarioDao = UsuarioDao(helper)
    private val esquemaDao = EsquemaDao(helper)

    suspend fun verificarVersion(): Resultado<ResultadoVersion> = withContext(Dispatchers.IO) {
        try {
            val versionLocal = BuildConfig.VERSION_CODE
            val versionRemota = api.consultarVersionRemota()
            val mensaje = when {
                versionLocal < versionRemota ->
                    "Su versión ($versionLocal) es inferior a la actual ($versionRemota). Debe actualizar la aplicación."
                versionLocal > versionRemota ->
                    "Su versión ($versionLocal) es superior a la publicada ($versionRemota)."
                else -> "La aplicación está actualizada (versión $versionRemota)."
            }
            Resultado.Exito(ResultadoVersion(versionLocal, versionRemota, mensaje))
        } catch (e: Exception) {
            Resultado.Error("No se pudo verificar la versión: ${e.message ?: "error de conexión"}")
        }
    }

    suspend fun iniciarSesion(): Resultado<Usuario> = withContext(Dispatchers.IO) {
        try {
            val usuario = api.autenticar()
            usuarioDao.guardar(usuario)
            Resultado.Exito(usuario)
        } catch (e: Exception) {
            Resultado.Error(e.message ?: "Error desconocido al iniciar sesión")
        }
    }

    suspend fun obtenerUsuarioLocal(): Usuario? = withContext(Dispatchers.IO) {
        usuarioDao.obtener()
    }

    suspend fun cerrarSesion(): Resultado<Unit> = withContext(Dispatchers.IO) {
        try {
            usuarioDao.eliminar()
            Resultado.Exito(Unit)
        } catch (e: Exception) {
            Resultado.Error("No se pudo cerrar la sesión: ${e.message ?: "error de almacenamiento"}")
        }
    }

    suspend fun sincronizarEsquema(): Resultado<List<TablaEsquema>> = withContext(Dispatchers.IO) {
        try {
            val tablas = api.obtenerEsquema()
            esquemaDao.guardarTodo(tablas)
            Resultado.Exito(tablas)
        } catch (e: Exception) {
            Resultado.Error("No se pudo sincronizar el esquema: ${e.message ?: "error de conexión"}")
        }
    }

    suspend fun obtenerTablas(): Resultado<List<TablaEsquema>> = withContext(Dispatchers.IO) {
        try {
            val locales = esquemaDao.obtenerTodo()
            if (locales.isNotEmpty()) {
                Resultado.Exito(locales)
            } else {
                sincronizarEsquema()
            }
        } catch (e: Exception) {
            Resultado.Error("No se pudieron leer las tablas: ${e.message ?: "error de almacenamiento"}")
        }
    }

    suspend fun obtenerLocalidades(): Resultado<List<Localidad>> = withContext(Dispatchers.IO) {
        try {
            Resultado.Exito(api.obtenerLocalidades())
        } catch (e: Exception) {
            Resultado.Error("No se pudieron obtener las localidades: ${e.message ?: "error de conexión"}")
        }
    }
}
