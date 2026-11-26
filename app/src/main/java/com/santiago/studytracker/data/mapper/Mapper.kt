package com.santiago.studytracker.data.mapper

import com.santiago.studytracker.data.database.entity.*
import com.santiago.studytracker.domain.model.*

fun MateriaEntity.toDomain() = Materia(idMateria, nombre, profesor, colorHex)
fun Materia.toEntity() = MateriaEntity(idMateria, nombre, profesor, colorHex)

fun TareaEntity.toDomain() = Tarea(
    idTarea, titulo, fechaEntrega, horaEntrega, duracion,
    dificultad, nivelUrgencia, detalles, completada, idMateria
)
fun Tarea.toEntity() = TareaEntity(
    idTarea, titulo, fechaEntrega, horaEntrega, duracion,
    dificultad, nivelUrgencia, detalles, completada, idMateria
)

fun NotaEntity.toDomain() = Nota(idNota, titulo, contenido, fecha, idMateria)
fun Nota.toEntity() = NotaEntity(idNota, titulo, contenido, fecha, idMateria)

fun RecursoEntity.toDomain() = Recurso(idRecurso, titulo, tipo, ubicacion, idMateria)
fun Recurso.toEntity() = RecursoEntity(idRecurso, titulo, tipo, ubicacion, idMateria)

fun SesionEstudioEntity.toDomain() = SesionEstudio(idSesion, tema, minutos, fecha, completada, idMateria)
fun SesionEstudio.toEntity() = SesionEstudioEntity(idSesion, tema, minutos, fecha, completada, idMateria)