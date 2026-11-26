package com.santiago.studytracker.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.santiago.studytracker.data.database.entity.TareaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTarea(tarea: TareaEntity)

    @Update
    suspend fun actualizarTarea(tarea: TareaEntity)

    @Delete
    suspend fun eliminarTarea(tarea: TareaEntity)

    @Query("SELECT * FROM tareas ORDER BY idTarea DESC")
    fun obtenerTareas(): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE idMateria = :idMateria")
    fun obtenerTareasPorMateria(idMateria: Int): Flow<List<TareaEntity>>
}