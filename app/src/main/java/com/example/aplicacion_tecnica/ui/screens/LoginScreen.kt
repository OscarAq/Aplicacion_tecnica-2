package com.example.aplicacion_tecnica.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplicacion_tecnica.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicacion_tecnica.ui.AppViewModel

@Composable
fun LoginScreen(vm: AppViewModel, alAutenticar: () -> Unit) {
    val mensajeVersion by vm.mensajeVersion.collectAsStateWithLifecycle()
    val versionActualizada by vm.versionActualizada.collectAsStateWithLifecycle()
    val verificandoVersion by vm.verificandoVersion.collectAsStateWithLifecycle()
    val mensajeLogin by vm.mensajeLogin.collectAsStateWithLifecycle()
    val cargandoLogin by vm.cargandoLogin.collectAsStateWithLifecycle()
    val sesionIniciada by vm.sesionIniciada.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { vm.verificarVersion() }
    LaunchedEffect(sesionIniciada) { if (sesionIniciada) alAutenticar() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_interrapidisimo_logo),
                contentDescription = "Logo de Inter Rapidísimo",
                modifier = Modifier.size(48.dp)
            )
            Text("INTERRAPIDÍSIMO", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(16.dp))
        Text("Bienvenido", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Inicia sesión para consultar el esquema de datos y las localidades disponibles.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Estado de la aplicación", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    mensajeVersion,
                    color = if (versionActualizada == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (verificandoVersion) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    OutlinedButton(onClick = vm::verificarVersion, modifier = Modifier.align(Alignment.End)) {
                        Text("Verificar de nuevo")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = vm::iniciarSesion,
            enabled = !cargandoLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (cargandoLogin) "Conectando…" else "Iniciar sesión")
        }
        if (cargandoLogin) {
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        if (mensajeLogin.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(mensajeLogin, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Se usarán las credenciales de prueba del ejercicio. Requiere conexión a Internet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
