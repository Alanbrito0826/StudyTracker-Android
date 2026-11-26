package com.santiago.studytracker.domain.model

data class Tarea(
    val idTarea: Int = 0,
    val titulo: String = "",
    val fechaEntrega: String = "",
    val horaEntrega: String = "",
    val duracion: String = "",
    val dificultad: String = "Media",
    val nivelUrgencia: Int = 2,
    val detalles: String = "",
    val completada: Boolean = false,
    val idMateria: Int = 0
)