package com.santiago.studytracker.data.database.dao

import androidx.room.*
import com.santiago.studytracker.data.database.entity.NotaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarNota(nota: NotaEntity)

    @Update
    suspend fun actualizarNota(nota: NotaEntity)

    @Delete
    suspend fun eliminarNota(nota: NotaEntity)

    @Query("SELECT * FROM notas WHERE idMateria = :idMateria ORDER BY idNota DESC")
    fun obtenerNotasPorMateria(idMateria: Int): Flow<List<NotaEntity>>
}