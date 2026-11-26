package com.santiago.studytracker.data.database.dao

import androidx.room.*
import com.santiago.studytracker.data.database.entity.SesionEstudioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SesionEstudioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarSesion(sesion: SesionEstudioEntity)

    @Update
    suspend fun actualizarSesion(sesion: SesionEstudioEntity)

    @Delete
    suspend fun eliminarSesion(sesion: SesionEstudioEntity)

    @Query("SELECT * FROM sesiones_estudio ORDER BY idSesion DESC")
    fun obtenerTodasLasSesiones(): Flow<List<SesionEstudioEntity>>
}