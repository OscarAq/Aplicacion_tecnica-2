package com.example.aplicacion_tecnica.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
fun TablasScreen(vm: AppViewModel) {
    val tablas by vm.tablas.collectAsStateWithLifecycle()
    val cargando by vm.cargando.collectAsStateWithLifecycle()
    val error by vm.mensajeError.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargarTablas() }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Tablas del esquema", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Total: ${tablas.size}", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        when {
            cargando -> CircularProgressIndicator()
            error.isNotBlank() -> Text(error, color = MaterialTheme.colorScheme.error)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tablas) { tabla ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(tabla.nombreTabla, fontWeight = FontWeight.Bold)
                            Text("PK: ${tabla.pk}")
                            Text("N° de campos: ${tabla.numeroCampos}")
                        }
                    }
                }
            }
        }
    }
}
