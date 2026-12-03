package com.example.aplicacion_tecnica.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicacion_tecnica.ui.AppViewModel

@Composable
fun LoginScreen(vm: AppViewModel, alAutenticar: () -> Unit) {
    val mensajeVersion by vm.mensajeVersion.collectAsStateWithLifecycle()
    val mensajeLogin by vm.mensajeLogin.collectAsStateWithLifecycle()
    val cargando by vm.cargando.collectAsStateWithLifecycle()
    val sesionIniciada by vm.sesionIniciada.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { vm.verificarVersion() }
    LaunchedEffect(sesionIniciada) { if (sesionIniciada) alAutenticar() }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Prueba Técnica", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Ingeniería de Software II", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Control de Versiones", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(mensajeVersion)
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = { vm.iniciarSesion() }, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
            Text(if (cargando) "Autenticando..." else "Iniciar sesión")
        }
        Spacer(Modifier.height(16.dp))
        if (cargando) CircularProgressIndicator()
        if (mensajeLogin.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            Text(mensajeLogin, color = MaterialTheme.colorScheme.error)
        }
    }
}
