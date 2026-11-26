package com.santiago.studytracker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.santiago.studytracker.domain.model.Nota
import com.santiago.studytracker.domain.model.Recurso
import com.santiago.studytracker.domain.model.Tarea
import com.santiago.studytracker.presentation.StudyViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SegundaPantalla(
    navController: NavController,
    viewModel: StudyViewModel
) {
    val materia by viewModel.materiaActiva.collectAsState()
    val tareas by viewModel.tareasMateriaActiva.collectAsState()
    val notas by viewModel.notasMateriaActiva.collectAsState()
    val recursos by viewModel.recursosMateriaActiva.collectAsState()

    var tabSeleccionada by remember { mutableIntStateOf(0) } // 0 = Tareas, 1 = Apuntes, 2 = Recursos
    var textoBusqueda by remember { mutableStateOf("") }

    var mostrarDialogoTarea by remember { mutableStateOf(false) }
    var tareaSeleccionada by remember { mutableStateOf<Tarea?>(null) }

    var mostrarDialogoNota by remember { mutableStateOf(false) }
    var notaAEditar by remember { mutableStateOf<Nota?>(null) }

    var mostrarDialogoRecurso by remember { mutableStateOf(false) }
    var recursoAEditar by remember { mutableStateOf<Recurso?>(null) }

    val titulosTabs = listOf("Tareas (${tareas.size})", "Apuntes (${notas.size})", "Recursos (${recursos.size})")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = materia?.nombre ?: "Materia", fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = materia?.profesor?.ifBlank { "Gestión de materia" } ?: "Gestión de materia",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    when (tabSeleccionada) {
                        0 -> mostrarDialogoTarea = true
                        1 -> {
                            notaAEditar = null
                            mostrarDialogoNota = true
                        }
                        2 -> {
                            recursoAEditar = null
                            mostrarDialogoRecurso = true
                        }
                    }
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "Agregar") },
                text = {
                    Text(
                        when (tabSeleccionada) {
                            0 -> "Tarea"
                            1 -> "Apunte"
                            else -> "Recurso"
                        }
                    )
                },
                shape = RoundedCornerShape(18.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            TabRow(selectedTabIndex = tabSeleccionada) {
                titulosTabs.forEachIndexed { index, titulo ->
                    Tab(
                        selected = tabSeleccionada == index,
                        onClick = { tabSeleccionada = index },
                        text = { Text(titulo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                placeholder = { Text("Filtrar en esta sección...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (tabSeleccionada) {
                // PESTAÑA 0: TAREAS
                0 -> {
                    val lista = tareas.filter {
                        textoBusqueda.isBlank() || it.titulo.contains(textoBusqueda, ignoreCase = true)
                    }
                    if (lista.isEmpty()) {
                        MensajeListaVacia("No hay tareas en esta materia. Toca '+ Tarea' para agregar una.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(lista, key = { it.idTarea }) { tarea ->
                                TarjetaTareaItem(
                                    tarea = tarea,
                                    subtituloMateria = "Dificultad: ${tarea.dificultad}",
                                    onClick = { tareaSeleccionada = tarea },
                                    onToggleCompletada = { viewModel.actualizarTarea(tarea.copy(completada = it)) },
                                    onEliminar = { viewModel.eliminarTarea(tarea) }
                                )
                            }
                        }
                    }
                }

                // PESTAÑA 1: APUNTES (CRUD NotaEntity)
                1 -> {
                    val lista = notas.filter {
                        textoBusqueda.isBlank() ||
                                it.titulo.contains(textoBusqueda, ignoreCase = true) ||
                                it.contenido.contains(textoBusqueda, ignoreCase = true)
                    }
                    if (lista.isEmpty()) {
                        MensajeListaVacia("Sin apuntes guardados. Toca '+ Apunte' para crear notas de clase.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(lista, key = { it.idNota }) { nota ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            notaAEditar = nota
                                            mostrarDialogoNota = true
                                        },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(nota.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            IconButton(onClick = { viewModel.eliminarNota(nota) }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Eliminar apunte",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                        Text(nota.contenido, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Actualizado: ${nota.fecha} • Toca para editar",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // PESTAÑA 2: RECURSOS (CRUD RecursoEntity)
                2 -> {
                    val lista = recursos.filter {
                        textoBusqueda.isBlank() || it.titulo.contains(textoBusqueda, ignoreCase = true)
                    }
                    if (lista.isEmpty()) {
                        MensajeListaVacia("Sin recursos guardados. Agrega libros, enlaces o PDFs de apoyo.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(lista, key = { it.idRecurso }) { recurso ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            recursoAEditar = recurso
                                            mostrarDialogoRecurso = true
                                        },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = recurso.tipo,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(recurso.titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            if (recurso.ubicacion.isNotBlank()) {
                                                Text(
                                                    text = recurso.ubicacion,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        IconButton(onClick = { viewModel.eliminarRecurso(recurso) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Eliminar recurso",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIÁLOGO NUEVA TAREA CON CALENDARIO (DatePicker) Y RELOJ (TimePicker) ---
    if (mostrarDialogoTarea) {
        DialogoNuevaTareaConCalendarioYReloj(
            onDismiss = { mostrarDialogoTarea = false },
            onGuardar = { titulo, fecha, hora, duracion, dificultad, urgencia, detalles ->
                viewModel.agregarTarea(titulo, fecha, hora, duracion, dificultad, urgencia, detalles)
                mostrarDialogoTarea = false
            }
        )
    }

    tareaSeleccionada?.let { tarea ->
        DialogoDetalleTarea(
            tarea = tarea,
            nombreMateria = materia?.nombre ?: "Materia",
            onDismiss = { tareaSeleccionada = null },
            onToggleCompletada = {
                viewModel.actualizarTarea(tarea.copy(completada = !tarea.completada))
                tareaSeleccionada = null
            },
            onEliminar = {
                viewModel.eliminarTarea(tarea)
                tareaSeleccionada = null
            }
        )
    }

    // --- DIÁLOGO APUNTE (INSERT / UPDATE) ---
    if (mostrarDialogoNota) {
        var titulo by remember(notaAEditar) { mutableStateOf(notaAEditar?.titulo ?: "") }
        var contenido by remember(notaAEditar) { mutableStateOf(notaAEditar?.contenido ?: "") }
        var errorLocal by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoNota = false },
            title = { Text(if (notaAEditar == null) "Nuevo apunte" else "Editar apunte", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it; errorLocal = null },
                        label = { Text("Tema o título *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contenido,
                        onValueChange = { contenido = it; errorLocal = null },
                        label = { Text("Contenido del apunte *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorLocal?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titulo.isBlank() || contenido.isBlank()) {
                        errorLocal = "Completa ambos campos antes de guardar."
                    } else {
                        if (notaAEditar == null) {
                            viewModel.agregarNota(titulo, contenido)
                        } else {
                            viewModel.actualizarNota(notaAEditar!!.copy(titulo = titulo.trim(), contenido = contenido.trim()))
                        }
                        mostrarDialogoNota = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoNota = false }) { Text("Cancelar") }
            }
        )
    }

    // --- DIÁLOGO RECURSO (INSERT / UPDATE) ---
    if (mostrarDialogoRecurso) {
        var titulo by remember(recursoAEditar) { mutableStateOf(recursoAEditar?.titulo ?: "") }
        var tipo by remember(recursoAEditar) { mutableStateOf(recursoAEditar?.tipo ?: "Enlace") }
        var ubicacion by remember(recursoAEditar) { mutableStateOf(recursoAEditar?.ubicacion ?: "") }
        var errorLocal by remember { mutableStateOf<String?>(null) }
        val tipos = listOf("Enlace", "PDF", "Libro", "Video")

        AlertDialog(
            onDismissRequest = { mostrarDialogoRecurso = false },
            title = { Text(if (recursoAEditar == null) "Nuevo recurso" else "Editar recurso", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it; errorLocal = null },
                        label = { Text("Nombre del material *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tipos.forEach { op ->
                            FilterChip(
                                selected = tipo == op,
                                onClick = { tipo = op },
                                label = { Text(op, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = ubicacion,
                        onValueChange = { ubicacion = it },
                        label = { Text("URL, página o referencia") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorLocal?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titulo.isBlank()) {
                        errorLocal = "Escribe el nombre del recurso."
                    } else {
                        if (recursoAEditar == null) {
                            viewModel.agregarRecurso(titulo, tipo, ubicacion)
                        } else {
                            viewModel.actualizarRecurso(
                                recursoAEditar!!.copy(titulo = titulo.trim(), tipo = tipo, ubicacion = ubicacion.trim())
                            )
                        }
                        mostrarDialogoRecurso = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRecurso = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun MensajeListaVacia(texto: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Text(
            text = texto,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoNuevaTareaConCalendarioYReloj(
    onDismiss: () -> Unit,
    onGuardar: (
        titulo: String,
        fechaEntrega: String,
        horaEntrega: String,
        duracion: String,
        dificultad: String,
        nivelUrgencia: Int,
        detalles: String
    ) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var fechaEntrega by remember { mutableStateOf("") }
    var horaEntrega by remember { mutableStateOf("") }
    var duracion by remember { mutableStateOf("") }
    var dificultad by remember { mutableStateOf("Media") }
    var nivelUrgencia by remember { mutableIntStateOf(2) }
    var detalles by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    var abrirCalendario by remember { mutableStateOf(false) }
    var abrirReloj by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val calendarActual = remember { Calendar.getInstance() }
    val timePickerState = rememberTimePickerState(
        initialHour = calendarActual.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendarActual.get(Calendar.MINUTE),
        is24Hour = true
    )

    val opcionesDificultad = listOf("Fácil", "Media", "Difícil")
    val opcionesUrgencia = listOf(1 to "Baja", 2 to "Media", 3 to "Urgente")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva tarea", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        titulo = it
                        errorValidacion = null
                    },
                    label = { Text("Título de la tarea *") },
                    singleLine = true,
                    isError = errorValidacion != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Botón selector de Calendario
                OutlinedCard(
                    onClick = { abrirCalendario = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Fecha límite de entrega",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = fechaEntrega.ifBlank { "Toca para abrir calendario" },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Seleccionar fecha",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Botón selector de Reloj
                OutlinedCard(
                    onClick = { abrirReloj = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hora límite",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = horaEntrega.ifBlank { "Toca para abrir reloj" },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Seleccionar hora",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedTextField(
                    value = duracion,
                    onValueChange = { duracion = it },
                    label = { Text("Duración aproximada") },
                    placeholder = { Text("Ej. 1 hora 30 min") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text(
                        text = "Dificultad",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        opcionesDificultad.forEach { opcion ->
                            FilterChip(
                                selected = dificultad == opcion,
                                onClick = { dificultad = opcion },
                                label = { Text(opcion, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "Nivel de urgencia",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        opcionesUrgencia.forEach { (nivel, etiqueta) ->
                            val colorChip = colorUrgencia(nivel)
                            FilterChip(
                                selected = nivelUrgencia == nivel,
                                onClick = { nivelUrgencia = nivel },
                                label = { Text(etiqueta, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorChip.copy(alpha = 0.22f),
                                    selectedLabelColor = colorChip
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = detalles,
                    onValueChange = { detalles = it },
                    label = { Text("Detalles o instrucciones") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                errorValidacion?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isBlank()) {
                        errorValidacion = "El título de la tarea es obligatorio."
                    } else {
                        onGuardar(titulo, fechaEntrega, horaEntrega, duracion, dificultad, nivelUrgencia, detalles)
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )

    // --- DIÁLOGO DE CALENDARIO NATIVO ---
    if (abrirCalendario) {
        DatePickerDialog(
            onDismissRequest = { abrirCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            sdf.timeZone = TimeZone.getTimeZone("UTC")
                            fechaEntrega = sdf.format(Date(millis))
                        }
                        abrirCalendario = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { abrirCalendario = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // --- DIÁLOGO DE RELOJ NATIVO ---
    if (abrirReloj) {
        AlertDialog(
            onDismissRequest = { abrirReloj = false },
            title = { Text("Selecciona la hora", fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        horaEntrega = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        abrirReloj = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { abrirReloj = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}