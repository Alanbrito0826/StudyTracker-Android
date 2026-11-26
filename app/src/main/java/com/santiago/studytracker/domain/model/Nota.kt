package com.santiago.studytracker.domain.model

data class Nota(
    val idNota: Int = 0,
    val titulo: String = "",
    val contenido: String = "",
    val fecha: String = "",
    val idMateria: Int = 0
)