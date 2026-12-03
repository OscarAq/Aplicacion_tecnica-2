package com.example.aplicacion_tecnica.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
fun TablasScreen(vm: AppViewModel, alVolver: () -> Unit) {
    val tablas by vm.tablas.collectAsStateWithLifecycle()
    val cargando by vm.cargandoTablas.collectAsStateWithLifecycle()
    val error by vm.errorTablas.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargarTablas() }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = alVolver) { Text("Volver") }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Esquema de datos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${tablas.size} tablas almacenadas", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = vm::sincronizarEsquema, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
            Text(if (cargando) "Sincronizando…" else "Sincronizar ahora")
        }
        Spacer(Modifier.height(12.dp))
        when {
            cargando -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            error.isNotBlank() -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = vm::cargarTablas) { Text("Reintentar") }
            }
            tablas.isEmpty() -> Text("No hay tablas guardadas. Sincroniza para descargar el esquema.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tablas, key = { it.nombreTabla }) { tabla ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(tabla.nombreTabla, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Clave primaria: ${tabla.pk.ifBlank { "No especificada" }}", style = MaterialTheme.typography.bodyMedium)
                            Text("Campos: ${tabla.numeroCampos}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
