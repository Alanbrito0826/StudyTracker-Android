package com.santiago.studytracker.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sesiones_estudio",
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
data class SesionEstudioEntity(
    @PrimaryKey(autoGenerate = true)
    val idSesion: Int = 0,
    val tema: String = "",
    val minutos: Int = 25,
    val fecha: String = "",
    val completada: Boolean = true,
    val idMateria: Int = 0
)