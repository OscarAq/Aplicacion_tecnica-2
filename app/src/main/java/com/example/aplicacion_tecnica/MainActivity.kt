package com.example.aplicacion_tecnica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.aplicacion_tecnica.ui.NavegacionApp
import com.example.aplicacion_tecnica.ui.theme.Aplicacion_tecnicaTheme

/**
 * Actividad principal y único punto de entrada de la aplicación.
 *
 * Solo se encarga de montar el tema y la navegación. Toda la lógica vive
 * en las capas de datos y presentación, cumpliendo con la separación de
 * responsabilidades (SOLID).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Aplicacion_tecnicaTheme {
                // Carga el grafo de navegación con las 4 pantallas
                // (Login, Home, Tablas, Localidades).
                NavegacionApp()
            }
        }
    }
}
