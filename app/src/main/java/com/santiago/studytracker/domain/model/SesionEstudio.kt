package com.santiago.studytracker.domain.model

data class SesionEstudio(
    val idSesion: Int = 0,
    val tema: String = "",
    val minutos: Int = 25,
    val fecha: String = "",
    val completada: Boolean = true,
    val idMateria: Int = 0
)