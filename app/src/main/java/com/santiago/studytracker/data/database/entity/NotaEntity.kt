package com.santiago.studytracker.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notas",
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
data class NotaEntity(
    @PrimaryKey(autoGenerate = true)
    val idNota: Int = 0,
    val titulo: String = "",
    val contenido: String = "",
    val fecha: String = "",
    val idMateria: Int = 0
)