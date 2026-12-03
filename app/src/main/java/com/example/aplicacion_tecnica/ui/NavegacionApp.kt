package com.example.aplicacion_tecnica.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aplicacion_tecnica.ui.screens.HomeScreen
import com.example.aplicacion_tecnica.ui.screens.LocalidadesScreen
import com.example.aplicacion_tecnica.ui.screens.LoginScreen
import com.example.aplicacion_tecnica.ui.screens.TablasScreen

object Rutas {
    const val LOGIN = "login"
    const val HOME = "home"
    const val TABLAS = "tablas"
    const val LOCALIDADES = "localidades"
}

@Composable
fun NavegacionApp() {
    val navController = rememberNavController()
    val vm: AppViewModel = viewModel()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.LOGIN) {
                LoginScreen(vm = vm) {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            composable(Rutas.HOME) {
                HomeScreen(
                    vm = vm,
                    irATablas = { navController.navigate(Rutas.TABLAS) { launchSingleTop = true } },
                    irALocalidades = { navController.navigate(Rutas.LOCALIDADES) { launchSingleTop = true } },
                    alCerrarSesion = {
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(Rutas.HOME) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Rutas.TABLAS) {
                TablasScreen(vm = vm, alVolver = { navController.popBackStack() })
            }
            composable(Rutas.LOCALIDADES) {
                LocalidadesScreen(vm = vm, alVolver = { navController.popBackStack() })
            }
        }
    }
}
