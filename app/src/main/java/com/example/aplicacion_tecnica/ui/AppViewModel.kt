package com.example.aplicacion_tecnica.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacion_tecnica.data.model.Localidad
import com.example.aplicacion_tecnica.data.model.Resultado
import com.example.aplicacion_tecnica.data.model.TablaEsquema
import com.example.aplicacion_tecnica.data.model.Usuario
import com.example.aplicacion_tecnica.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Estado y acciones compartidos por las pantallas. */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppRepository(application)

    private val _verificandoVersion = MutableStateFlow(false)
    val verificandoVersion: StateFlow<Boolean> = _verificandoVersion
    private val _mensajeVersion = MutableStateFlow("Verificando versión...")
    val mensajeVersion: StateFlow<String> = _mensajeVersion
    private val _versionActualizada = MutableStateFlow<Boolean?>(null)
    val versionActualizada: StateFlow<Boolean?> = _versionActualizada

    private val _cargandoLogin = MutableStateFlow(false)
    val cargandoLogin: StateFlow<Boolean> = _cargandoLogin
    private val _mensajeLogin = MutableStateFlow("")
    val mensajeLogin: StateFlow<String> = _mensajeLogin
    private val _sesionIniciada = MutableStateFlow(false)
    val sesionIniciada: StateFlow<Boolean> = _sesionIniciada
    private val _sesionCerrada = MutableStateFlow(false)
    val sesionCerrada: StateFlow<Boolean> = _sesionCerrada
    private val _cerrandoSesion = MutableStateFlow(false)
    val cerrandoSesion: StateFlow<Boolean> = _cerrandoSesion
    private val _errorCerrarSesion = MutableStateFlow("")
    val errorCerrarSesion: StateFlow<String> = _errorCerrarSesion

    private val _cargandoTablas = MutableStateFlow(false)
    val cargandoTablas: StateFlow<Boolean> = _cargandoTablas
    private val _errorTablas = MutableStateFlow("")
    val errorTablas: StateFlow<String> = _errorTablas
    private val _tablas = MutableStateFlow<List<TablaEsquema>>(emptyList())
    val tablas: StateFlow<List<TablaEsquema>> = _tablas

    private val _cargandoLocalidades = MutableStateFlow(false)
    val cargandoLocalidades: StateFlow<Boolean> = _cargandoLocalidades
    private val _errorLocalidades = MutableStateFlow("")
    val errorLocalidades: StateFlow<String> = _errorLocalidades
    private val _localidades = MutableStateFlow<List<Localidad>>(emptyList())
    val localidades: StateFlow<List<Localidad>> = _localidades

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    fun verificarVersion() {
        if (_verificandoVersion.value) return
        viewModelScope.launch {
            _verificandoVersion.value = true
            _versionActualizada.value = null
            try {
                when (val resultado = repo.verificarVersion()) {
                    is Resultado.Exito -> {
                        _mensajeVersion.value = resultado.dato.mensaje
                        _versionActualizada.value = resultado.dato.versionLocal == resultado.dato.versionRemota
                    }
                    is Resultado.Error -> _mensajeVersion.value = resultado.mensaje
                }
            } finally {
                _verificandoVersion.value = false
            }
        }
    }

    fun iniciarSesion() {
        if (_cargandoLogin.value) return
        viewModelScope.launch {
            _sesionCerrada.value = false
            _cargandoLogin.value = true
            _mensajeLogin.value = ""
            try {
                when (val resultado = repo.iniciarSesion()) {
                    is Resultado.Exito -> {
                        _usuario.value = resultado.dato
                        _sesionIniciada.value = true
                    }
                    is Resultado.Error -> _mensajeLogin.value = resultado.mensaje
                }
            } finally {
                _cargandoLogin.value = false
            }
        }
    }

    fun cerrarSesion() {
        if (_cerrandoSesion.value) return
        viewModelScope.launch {
            _cerrandoSesion.value = true
            _errorCerrarSesion.value = ""
            try {
                when (val resultado = repo.cerrarSesion()) {
                    is Resultado.Exito -> {
                        _usuario.value = null
                        _sesionIniciada.value = false
                        _mensajeLogin.value = ""
                        _sesionCerrada.value = true
                    }
                    is Resultado.Error -> _errorCerrarSesion.value = resultado.mensaje
                }
            } finally {
                _cerrandoSesion.value = false
            }
        }
    }

    fun cargarUsuarioLocal() {
        viewModelScope.launch { _usuario.value = repo.obtenerUsuarioLocal() }
    }

    fun cargarTablas() = cargarTablas(forzarSincronizacion = false)

    fun sincronizarEsquema() = cargarTablas(forzarSincronizacion = true)

    private fun cargarTablas(forzarSincronizacion: Boolean) {
        if (_cargandoTablas.value) return
        viewModelScope.launch {
            _cargandoTablas.value = true
            _errorTablas.value = ""
            try {
                val resultado = if (forzarSincronizacion) repo.sincronizarEsquema() else repo.obtenerTablas()
                when (resultado) {
                    is Resultado.Exito -> _tablas.value = resultado.dato
                    is Resultado.Error -> _errorTablas.value = resultado.mensaje
                }
            } finally {
                _cargandoTablas.value = false
            }
        }
    }

    fun cargarLocalidades() {
        if (_cargandoLocalidades.value) return
        viewModelScope.launch {
            _cargandoLocalidades.value = true
            _errorLocalidades.value = ""
            try {
                when (val resultado = repo.obtenerLocalidades()) {
                    is Resultado.Exito -> _localidades.value = resultado.dato
                    is Resultado.Error -> _errorLocalidades.value = resultado.mensaje
                }
            } finally {
                _cargandoLocalidades.value = false
            }
        }
    }
}
