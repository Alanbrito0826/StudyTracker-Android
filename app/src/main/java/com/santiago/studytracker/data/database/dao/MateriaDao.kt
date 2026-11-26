package com.santiago.studytracker.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.santiago.studytracker.data.database.entity.MateriaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MateriaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMateria(materia: MateriaEntity)

    @Update
    suspend fun actualizarMateria(materia: MateriaEntity)

    @Delete
    suspend fun eliminarMateria(materia: MateriaEntity)

    @Query("SELECT * FROM materias ORDER BY nombre ASC")
    fun obtenerMaterias(): Flow<List<MateriaEntity>>
}