package com.santiago.studytracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santiago.studytracker.domain.model.*
import com.santiago.studytracker.domain.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    fun limpiarError() {
        _mensajeError.value = null
    }

    // --- 1. MATERIAS ---
    val materias: StateFlow<List<Materia>> = repository.obtenerMaterias()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _materiaActiva = MutableStateFlow<Materia?>(null)
    val materiaActiva: StateFlow<Materia?> = _materiaActiva.asStateFlow()

    fun seleccionarMateria(materia: Materia) {
        _materiaActiva.value = materia
    }

    fun agregarMateria(nombre: String, profesor: String) {
        if (nombre.isBlank()) {
            _mensajeError.value = "El nombre de la materia no puede estar vacío."
            return
        }
        viewModelScope.launch {
            try {
                repository.insertarMateria(
                    Materia(nombre = nombre.trim(), profesor = profesor.trim())
                )
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo guardar la materia: ${e.localizedMessage}"
            }
        }
    }

    fun actualizarMateria(materia: Materia) {
        if (materia.nombre.isBlank()) {
            _mensajeError.value = "El nombre de la materia no puede quedar vacío."
            return
        }
        viewModelScope.launch {
            try {
                repository.actualizarMateria(materia)
                if (_materiaActiva.value?.idMateria == materia.idMateria) {
                    _materiaActiva.value = materia
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al actualizar la materia."
            }
        }
    }

    fun eliminarMateria(materia: Materia) {
        viewModelScope.launch {
            try {
                repository.eliminarMateria(materia)
                if (_materiaActiva.value?.idMateria == materia.idMateria) {
                    _materiaActiva.value = null
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al eliminar la materia."
            }
        }
    }

    // --- 2. TAREAS ---
    val todasLasTareas: StateFlow<List<Tarea>> = repository.obtenerTodasLasTareas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val tareasMateriaActiva: StateFlow<List<Tarea>> = _materiaActiva
        .flatMapLatest { m -> if (m != null) repository.obtenerTareasPorMateria(m.idMateria) else emptyFlow() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregarTarea(
        titulo: String,
        fechaEntrega: String,
        horaEntrega: String,
        duracion: String,
        dificultad: String,
        nivelUrgencia: Int,
        detalles: String
    ) {
        val id = _materiaActiva.value?.idMateria
        if (id == null) {
            _mensajeError.value = "Selecciona primero una materia para asignar la tarea."
            return
        }
        if (titulo.isBlank()) {
            _mensajeError.value = "Debes escribir un título para la tarea."
            return
        }
        viewModelScope.launch {
            try {
                repository.insertarTarea(
                    Tarea(
                        titulo = titulo.trim(),
                        fechaEntrega = fechaEntrega.ifBlank { "Sin fecha" },
                        horaEntrega = horaEntrega.ifBlank { "Sin hora" },
                        duracion = duracion.trim().ifBlank { "30 min" },
                        dificultad = dificultad,
                        nivelUrgencia = nivelUrgencia,
                        detalles = detalles.trim(),
                        completada = false,
                        idMateria = id
                    )
                )
            } catch (e: Exception) {
                _mensajeError.value = "Error al guardar la tarea."
            }
        }
    }

    fun actualizarTarea(tarea: Tarea) {
        viewModelScope.launch {
            try {
                repository.actualizarTarea(tarea)
            } catch (e: Exception) {
                _mensajeError.value = "Error al actualizar la tarea."
            }
        }
    }

    fun eliminarTarea(tarea: Tarea) {
        viewModelScope.launch {
            try {
                repository.eliminarTarea(tarea)
            } catch (e: Exception) {
                _mensajeError.value = "Error al eliminar la tarea."
            }
        }
    }

    // --- 3. NOTAS / APUNTES ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val notasMateriaActiva: StateFlow<List<Nota>> = _materiaActiva
        .flatMapLatest { m -> if (m != null) repository.obtenerNotasPorMateria(m.idMateria) else emptyFlow() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregarNota(titulo: String, contenido: String) {
        val id = _materiaActiva.value?.idMateria ?: return
        if (titulo.isBlank() || contenido.isBlank()) {
            _mensajeError.value = "Completa el título y el contenido del apunte."
            return
        }
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            try {
                repository.insertarNota(Nota(titulo = titulo.trim(), contenido = contenido.trim(), fecha = hoy, idMateria = id))
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo guardar el apunte."
            }
        }
    }

    fun actualizarNota(nota: Nota) {
        viewModelScope.launch {
            try {
                repository.actualizarNota(nota)
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo actualizar el apunte."
            }
        }
    }

    fun eliminarNota(nota: Nota) {
        viewModelScope.launch {
            try {
                repository.eliminarNota(nota)
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo eliminar el apunte."
            }
        }
    }

    // --- 4. RECURSOS ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val recursosMateriaActiva: StateFlow<List<Recurso>> = _materiaActiva
        .flatMapLatest { m -> if (m != null) repository.obtenerRecursosPorMateria(m.idMateria) else emptyFlow() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregarRecurso(titulo: String, tipo: String, ubicacion: String) {
        val id = _materiaActiva.value?.idMateria ?: return
        if (titulo.isBlank()) {
            _mensajeError.value = "El recurso debe tener un título."
            return
        }
        viewModelScope.launch {
            try {
                repository.insertarRecurso(
                    Recurso(titulo = titulo.trim(), tipo = tipo, ubicacion = ubicacion.trim(), idMateria = id)
                )
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo guardar el recurso."
            }
        }
    }

    fun actualizarRecurso(recurso: Recurso) {
        viewModelScope.launch {
            try {
                repository.actualizarRecurso(recurso)
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo actualizar el recurso."
            }
        }
    }

    fun eliminarRecurso(recurso: Recurso) {
        viewModelScope.launch {
            try {
                repository.eliminarRecurso(recurso)
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo eliminar el recurso."
            }
        }
    }

    // --- 5. SESIONES DE ESTUDIO ---
    val todasLasSesiones: StateFlow<List<SesionEstudio>> = repository.obtenerTodasLasSesiones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregarSesion(tema: String, minutos: Int, idMateria: Int) {
        if (idMateria == 0) {
            _mensajeError.value = "Crea o selecciona una materia antes de registrar una sesión."
            return
        }
        if (tema.isBlank() || minutos <= 0) {
            _mensajeError.value = "Ingresa un tema válido y una duración mayor a 0 minutos."
            return
        }
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            try {
                repository.insertarSesion(
                    SesionEstudio(tema = tema.trim(), minutos = minutos, fecha = hoy, completada = true, idMateria = idMateria)
                )
            } catch (e: Exception) {
                _mensajeError.value = "No se pudo registrar la sesión."
            }
        }
    }

    fun actualizarSesion(sesion: SesionEstudio) {
        viewModelScope.launch {
            try {
                repository.actualizarSesion(sesion)
            } catch (e: Exception) {
                _mensajeError.value = "Error al actualizar la sesión."
            }
        }
    }

    fun eliminarSesion(sesion: SesionEstudio) {
        viewModelScope.launch {
            try {
                repository.eliminarSesion(sesion)
            } catch (e: Exception) {
                _mensajeError.value = "Error al eliminar la sesión."
            }
        }
    }
}