package com.santiago.studytracker.domain.repository

import com.santiago.studytracker.domain.model.*
import kotlinx.coroutines.flow.Flow

interface StudyRepository {
    // Materias
    fun obtenerMaterias(): Flow<List<Materia>>
    suspend fun insertarMateria(materia: Materia)
    suspend fun actualizarMateria(materia: Materia)
    suspend fun eliminarMateria(materia: Materia)

    // Tareas
    fun obtenerTodasLasTareas(): Flow<List<Tarea>>
    fun obtenerTareasPorMateria(idMateria: Int): Flow<List<Tarea>>
    suspend fun insertarTarea(tarea: Tarea)
    suspend fun actualizarTarea(tarea: Tarea)
    suspend fun eliminarTarea(tarea: Tarea)

    // Notas
    fun obtenerNotasPorMateria(idMateria: Int): Flow<List<Nota>>
    suspend fun insertarNota(nota: Nota)
    suspend fun actualizarNota(nota: Nota)
    suspend fun eliminarNota(nota: Nota)

    // Recursos
    fun obtenerRecursosPorMateria(idMateria: Int): Flow<List<Recurso>>
    suspend fun insertarRecurso(recurso: Recurso)
    suspend fun actualizarRecurso(recurso: Recurso)
    suspend fun eliminarRecurso(recurso: Recurso)

    // Sesiones de Estudio
    fun obtenerTodasLasSesiones(): Flow<List<SesionEstudio>>
    suspend fun insertarSesion(sesion: SesionEstudio)
    suspend fun actualizarSesion(sesion: SesionEstudio)
    suspend fun eliminarSesion(sesion: SesionEstudio)
}