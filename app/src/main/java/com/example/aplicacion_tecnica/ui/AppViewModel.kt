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

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppRepository(application)
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando
    private val _mensajeVersion = MutableStateFlow("Verificando versión...")
    val mensajeVersion: StateFlow<String> = _mensajeVersion
    private val _mensajeLogin = MutableStateFlow("")
    val mensajeLogin: StateFlow<String> = _mensajeLogin
    private val _sesionIniciada = MutableStateFlow(false)
    val sesionIniciada: StateFlow<Boolean> = _sesionIniciada
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario
    private val _tablas = MutableStateFlow<List<TablaEsquema>>(emptyList())
    val tablas: StateFlow<List<TablaEsquema>> = _tablas
    private val _localidades = MutableStateFlow<List<Localidad>>(emptyList())
    val localidades: StateFlow<List<Localidad>> = _localidades
    private val _mensajeError = MutableStateFlow("")
    val mensajeError: StateFlow<String> = _mensajeError

    fun verificarVersion() {
        viewModelScope.launch {
            when (val r = repo.verificarVersion()) {
                is Resultado.Exito -> _mensajeVersion.value = r.dato.mensaje
                is Resultado.Error -> _mensajeVersion.value = r.mensaje
            }
        }
    }

    fun iniciarSesion() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeLogin.value = ""
            when (val r = repo.iniciarSesion()) {
                is Resultado.Exito -> {
                    _usuario.value = r.dato
                    _sesionIniciada.value = true
                    _mensajeLogin.value = "Autenticación exitosa."
                }
                is Resultado.Error -> _mensajeLogin.value = r.mensaje
            }
            _cargando.value = false
        }
    }

    fun cargarUsuarioLocal() {
        _usuario.value = repo.obtenerUsuarioLocal()
    }

    fun cargarTablas() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = ""
            when (val r = repo.obtenerTablas()) {
                is Resultado.Exito -> _tablas.value = r.dato
                is Resultado.Error -> _mensajeError.value = r.mensaje
            }
            _cargando.value = false
        }
    }

    fun cargarLocalidades() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = ""
            when (val r = repo.obtenerLocalidades()) {
                is Resultado.Exito -> _localidades.value = r.dato
                is Resultado.Error -> _mensajeError.value = r.mensaje
            }
            _cargando.value = false
        }
    }
}
