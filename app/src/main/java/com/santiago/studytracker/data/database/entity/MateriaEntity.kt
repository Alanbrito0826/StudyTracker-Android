package com.santiago.studytracker.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materias")
data class MateriaEntity(
    @PrimaryKey(autoGenerate = true)
    val idMateria: Int = 0,
    val nombre: String = "",
    val profesor: String = "",
    val colorHex: String = ""
)