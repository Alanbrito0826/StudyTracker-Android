package com.santiago.studytracker.domain.model

data class Recurso(
    val idRecurso: Int = 0,
    val titulo: String = "",
    val tipo: String = "Enlace",
    val ubicacion: String = "",
    val idMateria: Int = 0
)