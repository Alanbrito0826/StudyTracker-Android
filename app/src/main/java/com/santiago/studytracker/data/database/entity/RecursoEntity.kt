package com.santiago.studytracker.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recursos",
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
data class RecursoEntity(
    @PrimaryKey(autoGenerate = true)
    val idRecurso: Int = 0,
    val titulo: String = "",
    val tipo: String = "Enlace", // Enlace, PDF, Libro, Video
    val ubicacion: String = "",
    val idMateria: Int = 0
)