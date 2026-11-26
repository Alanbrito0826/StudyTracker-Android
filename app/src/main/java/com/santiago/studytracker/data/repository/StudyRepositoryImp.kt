package com.santiago.studytracker.data.repository

import com.santiago.studytracker.data.database.dao.*
import com.santiago.studytracker.data.mapper.toDomain
import com.santiago.studytracker.data.mapper.toEntity
import com.santiago.studytracker.domain.model.*
import com.santiago.studytracker.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepositoryImp @Inject constructor(
    private val materiaDao: MateriaDao,
    private val tareaDao: TareaDao,
    private val notaDao: NotaDao,
    private val recursoDao: RecursoDao,
    private val sesionEstudioDao: SesionEstudioDao
) : StudyRepository {

    override fun obtenerMaterias(): Flow<List<Materia>> =
        materiaDao.obtenerMaterias().map { list -> list.map { it.toDomain() } }
    override suspend fun insertarMateria(materia: Materia) = materiaDao.insertarMateria(materia.toEntity())
    override suspend fun actualizarMateria(materia: Materia) = materiaDao.actualizarMateria(materia.toEntity())
    override suspend fun eliminarMateria(materia: Materia) = materiaDao.eliminarMateria(materia.toEntity())

    override fun obtenerTodasLasTareas(): Flow<List<Tarea>> =
        tareaDao.obtenerTareas().map { list -> list.map { it.toDomain() } }
    override fun obtenerTareasPorMateria(idMateria: Int): Flow<List<Tarea>> =
        tareaDao.obtenerTareasPorMateria(idMateria).map { list -> list.map { it.toDomain() } }
    override suspend fun insertarTarea(tarea: Tarea) = tareaDao.insertarTarea(tarea.toEntity())
    override suspend fun actualizarTarea(tarea: Tarea) = tareaDao.actualizarTarea(tarea.toEntity())
    override suspend fun eliminarTarea(tarea: Tarea) = tareaDao.eliminarTarea(tarea.toEntity())

    override fun obtenerNotasPorMateria(idMateria: Int): Flow<List<Nota>> =
        notaDao.obtenerNotasPorMateria(idMateria).map { list -> list.map { it.toDomain() } }
    override suspend fun insertarNota(nota: Nota) = notaDao.insertarNota(nota.toEntity())
    override suspend fun actualizarNota(nota: Nota) = notaDao.actualizarNota(nota.toEntity())
    override suspend fun eliminarNota(nota: Nota) = notaDao.eliminarNota(nota.toEntity())

    override fun obtenerRecursosPorMateria(idMateria: Int): Flow<List<Recurso>> =
        recursoDao.obtenerRecursosPorMateria(idMateria).map { list -> list.map { it.toDomain() } }
    override suspend fun insertarRecurso(recurso: Recurso) = recursoDao.insertarRecurso(recurso.toEntity())
    override suspend fun actualizarRecurso(recurso: Recurso) = recursoDao.actualizarRecurso(recurso.toEntity())
    override suspend fun eliminarRecurso(recurso: Recurso) = recursoDao.eliminarRecurso(recurso.toEntity())

    override fun obtenerTodasLasSesiones(): Flow<List<SesionEstudio>> =
        sesionEstudioDao.obtenerTodasLasSesiones().map { list -> list.map { it.toDomain() } }
    override suspend fun insertarSesion(sesion: SesionEstudio) = sesionEstudioDao.insertarSesion(sesion.toEntity())
    override suspend fun actualizarSesion(sesion: SesionEstudio) = sesionEstudioDao.actualizarSesion(sesion.toEntity())
    override suspend fun eliminarSesion(sesion: SesionEstudio) = sesionEstudioDao.eliminarSesion(sesion.toEntity())
}