package com.santiago.studytracker.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tareas",
    foreignKeys = [
        ForeignKey(
            entity = MateriaEntity::class,
            parentColumns = ["idMateria"],
            childColumns = ["idMateria"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idMateria"])]
)
data class TareaEntity(
    @PrimaryKey(autoGenerate = true)
    val idTarea: Int = 0,
    val titulo: String = "",
    val fechaEntrega: String = "",
    val horaEntrega: String = "",
    val duracion: String = "",
    val dificultad: String = "Media",
    val nivelUrgencia: Int = 2, // 3 = Urgente, 2 = Media, 1 = Baja
    val detalles: String = "",
    val completada: Boolean = false,
    val idMateria: Int = 0
)