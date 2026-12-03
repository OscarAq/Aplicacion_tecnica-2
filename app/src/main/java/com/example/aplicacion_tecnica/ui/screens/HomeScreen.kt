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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicacion_tecnica.ui.AppViewModel

@Composable
fun HomeScreen(vm: AppViewModel, irATablas: () -> Unit, irALocalidades: () -> Unit) {
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { if (usuario == null) vm.cargarUsuarioLocal() }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Inicio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Datos del usuario", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FilaDato("Usuario:", usuario?.usuario)
                FilaDato("Identificación:", usuario?.identificacion)
                FilaDato("Nombre:", usuario?.nombre)
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = irATablas, modifier = Modifier.fillMaxWidth()) { Text("Tablas") }
        Button(onClick = irALocalidades, modifier = Modifier.fillMaxWidth()) { Text("Localidades") }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String?) {
    Text(text = "$etiqueta ${valor?.takeIf { it.isNotBlank() } ?: "-"}")
}
