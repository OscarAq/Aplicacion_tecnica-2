package com.example.aplicacion_tecnica.data.repository

import android.content.Context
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

class AppRepository(context: Context) {

    companion object {
        const val VERSION_LOCAL = 1
    }

    private val api = ApiService()
    private val helper = BaseDatosHelper(context.applicationContext)
    private val usuarioDao = UsuarioDao(helper)
    private val esquemaDao = EsquemaDao(helper)

    suspend fun verificarVersion(): Resultado<ResultadoVersion> = withContext(Dispatchers.IO) {
        try {
            val versionRemota = api.consultarVersionRemota()
            val mensaje = when {
                VERSION_LOCAL < versionRemota ->
                    "Su versión ($VERSION_LOCAL) es INFERIOR a la actual ($versionRemota). Debe actualizar la aplicación."
                VERSION_LOCAL > versionRemota ->
                    "Su versión ($VERSION_LOCAL) es SUPERIOR a la publicada ($versionRemota)."
                else -> "La aplicación está actualizada (versión $versionRemota)."
            }
            Resultado.Exito(ResultadoVersion(VERSION_LOCAL, versionRemota, mensaje))
        } catch (e: Exception) {
            Resultado.Error("No se pudo verificar la versión: ${e.message}")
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

    fun obtenerUsuarioLocal(): Usuario? = usuarioDao.obtener()

    suspend fun sincronizarEsquema(): Resultado<List<TablaEsquema>> = withContext(Dispatchers.IO) {
        try {
            val tablas = api.obtenerEsquema()
            esquemaDao.guardarTodo(tablas)
            Resultado.Exito(tablas)
        } catch (e: Exception) {
            Resultado.Error("No se pudo sincronizar el esquema: ${e.message}")
        }
    }

    suspend fun obtenerTablas(): Resultado<List<TablaEsquema>> = withContext(Dispatchers.IO) {
        try {
            if (esquemaDao.contar() == 0) {
                val resultado = sincronizarEsquema()
                if (resultado is Resultado.Error) return@withContext resultado
            }
            Resultado.Exito(esquemaDao.obtenerTodo())
        } catch (e: Exception) {
            Resultado.Error("No se pudieron leer las tablas: ${e.message}")
        }
    }

    suspend fun obtenerLocalidades(): Resultado<List<Localidad>> = withContext(Dispatchers.IO) {
        try {
            Resultado.Exito(api.obtenerLocalidades())
        } catch (e: Exception) {
            Resultado.Error("No se pudieron obtener las localidades: ${e.message}")
        }
    }
}
