package com.santiago.studytracker.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.santiago.studytracker.data.AppScreens
import com.santiago.studytracker.presentation.StudyViewModel

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()
    val viewModel: StudyViewModel = hiltViewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    val mostrarBarraInferior = rutaActual in listOf(
        AppScreens.PrimeraPantalla.route,
        AppScreens.TerceraPantalla.route,
        AppScreens.CuartaPantalla.route
    )

    Scaffold(
        bottomBar = {
            if (mostrarBarraInferior) {
                NavigationBar {
                    NavigationBarItem(
                        selected = rutaActual == AppScreens.PrimeraPantalla.route,
                        onClick = {
                            navController.navigate(AppScreens.PrimeraPantalla.route) {
                                popUpTo(AppScreens.PrimeraPantalla.route) { inclusive = true }
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = rutaActual == AppScreens.TerceraPantalla.route,
                        onClick = {
                            navController.navigate(AppScreens.TerceraPantalla.route) {
                                popUpTo(AppScreens.PrimeraPantalla.route)
                            }
                        },
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Enfoque") },
                        label = { Text("Enfoque") }
                    )
                    NavigationBarItem(
                        selected = rutaActual == AppScreens.CuartaPantalla.route,
                        onClick = {
                            navController.navigate(AppScreens.CuartaPantalla.route) {
                                popUpTo(AppScreens.PrimeraPantalla.route)
                            }
                        },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Progreso") },
                        label = { Text("Progreso") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppScreens.PrimeraPantalla.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppScreens.PrimeraPantalla.route) {
                PrimeraPantalla(navController = navController, viewModel = viewModel)
            }
            composable(AppScreens.SegundaPantalla.route) {
                SegundaPantalla(navController = navController, viewModel = viewModel)
            }
            composable(AppScreens.TerceraPantalla.route) {
                TerceraPantalla(viewModel = viewModel)
            }
            composable(AppScreens.CuartaPantalla.route) {
                CuartaPantalla(viewModel = viewModel)
            }
        }
    }
}