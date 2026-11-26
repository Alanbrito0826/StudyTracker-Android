package com.santiago.studytracker.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.santiago.studytracker.data.database.dao.*
import com.santiago.studytracker.data.database.entity.*

@Database(
    entities = [
        MateriaEntity::class,
        TareaEntity::class,
        NotaEntity::class,
        RecursoEntity::class,
        SesionEstudioEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun materiaDao(): MateriaDao
    abstract fun tareaDao(): TareaDao
    abstract fun notaDao(): NotaDao
    abstract fun recursoDao(): RecursoDao
    abstract fun sesionEstudioDao(): SesionEstudioDao
}