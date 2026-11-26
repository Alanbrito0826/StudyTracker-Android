package com.santiago.studytracker.data.database.dao

import androidx.room.*
import com.santiago.studytracker.data.database.entity.RecursoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecursoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecurso(recurso: RecursoEntity)

    @Update
    suspend fun actualizarRecurso(recurso: RecursoEntity)

    @Delete
    suspend fun eliminarRecurso(recurso: RecursoEntity)

    @Query("SELECT * FROM recursos WHERE idMateria = :idMateria ORDER BY idRecurso DESC")
    fun obtenerRecursosPorMateria(idMateria: Int): Flow<List<RecursoEntity>>
}