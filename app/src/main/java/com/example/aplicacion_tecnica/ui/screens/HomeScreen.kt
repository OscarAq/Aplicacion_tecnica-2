package com.example.aplicacion_tecnica.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
fun HomeScreen(
    vm: AppViewModel,
    irATablas: () -> Unit,
    irALocalidades: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    val usuario by vm.usuario.collectAsStateWithLifecycle()
    val sesionCerrada by vm.sesionCerrada.collectAsStateWithLifecycle()
    val cerrandoSesion by vm.cerrandoSesion.collectAsStateWithLifecycle()
    val errorCerrarSesion by vm.errorCerrarSesion.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { if (usuario == null) vm.cargarUsuarioLocal() }
    LaunchedEffect(sesionCerrada) { if (sesionCerrada) alCerrarSesion() }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Panel principal", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Tu sesión está activa.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Datos del usuario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FilaDato("Nombre", usuario?.nombre)
                FilaDato("Usuario", usuario?.usuario)
                FilaDato("Identificación", usuario?.identificacion)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Consultas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Button(onClick = irATablas, modifier = Modifier.fillMaxWidth()) { Text("Consultar tablas") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = irALocalidades, modifier = Modifier.fillMaxWidth()) { Text("Consultar localidades") }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = vm::cerrarSesion,
            enabled = !cerrandoSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (cerrandoSesion) "Cerrando sesión…" else "Cerrar sesión")
        }
        if (errorCerrarSesion.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(errorCerrarSesion, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String?) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor?.takeIf(String::isNotBlank) ?: "No disponible", style = MaterialTheme.typography.bodyLarge)
    }
}
