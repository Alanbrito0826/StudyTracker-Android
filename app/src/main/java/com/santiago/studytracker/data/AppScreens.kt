package com.santiago.studytracker.data

sealed class AppScreens(val route: String) {
    object PrimeraPantalla : AppScreens("primera_pantalla")
    object SegundaPantalla : AppScreens("segunda_pantalla")
    object TerceraPantalla : AppScreens("tercera_pantalla")
    object CuartaPantalla : AppScreens("cuarta_pantalla")
}