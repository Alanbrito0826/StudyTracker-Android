package com.santiago.studytracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.santiago.studytracker.R
import com.santiago.studytracker.data.AppScreens
import com.santiago.studytracker.domain.model.Materia
import com.santiago.studytracker.domain.model.Tarea
import com.santiago.studytracker.presentation.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrimeraPantalla(
    navController: NavController,
    viewModel: StudyViewModel
) {
    val materias by viewModel.materias.collectAsState()
    val todasLasTareas by viewModel.todasLasTareas.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    var textoBusqueda by remember { mutableStateOf("") }
    var mostrarDialogoMateria by remember { mutableStateOf(false) }
    var materiaAEditar by remember { mutableStateOf<Materia?>(null) }
    var tareaSeleccionada by remember { mutableStateOf<Tarea?>(null) }

    val materiasPorId = remember(materias) { materias.associateBy { it.idMateria } }

    val materiasFiltradas = materias.filter {
        it.nombre.contains(textoBusqueda, ignoreCase = true) ||
                it.profesor.contains(textoBusqueda, ignoreCase = true)
    }

    val tareasFiltradas = todasLasTareas.filter { tarea ->
        val nombreMateria = materiasPorId[tarea.idMateria]?.nombre.orEmpty()
        textoBusqueda.isBlank() ||
                tarea.titulo.contains(textoBusqueda, ignoreCase = true) ||
                nombreMateria.contains(textoBusqueda, ignoreCase = true)
    }

    val pendientesCount = todasLasTareas.count { !it.completada }
    val urgentesCount = todasLasTareas.count { !it.completada && it.nivelUrgencia == 3 }

    // Acentos suaves y elegantes que combinan con Material 3
    val acentosMateria = listOf(
        Color(0xFF4F46E5), // Índigo
        Color(0xFF0D9488), // Verde azulado
        Color(0xFFDB2777), // Frambuesa
        Color(0xFFD97706), // Ámbar cálido
        Color(0xFF2563EB)  // Azul cobalto
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                        Text(
                            text = "Panel académico y prioridades",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    materiaAEditar = null
                    mostrarDialogoMateria = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "Nueva materia") },
                text = { Text("Materia") },
                shape = RoundedCornerShape(18.dp)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Alerta personalizada si ocurre un error de validación
            mensajeError?.let { error ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(onClick = { viewModel.limpiarError() }) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar aviso")
                            }
                        }
                    }
                }
            }

            // 1. Resumen rápido
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TarjetaResumen(
                        titulo = "Materias",
                        valor = "${materias.size}",
                        colorFondo = Color(0xFF4F46E5).copy(alpha = 0.12f),
                        colorTexto = Color(0xFF4F46E5),
                        modifier = Modifier.weight(1f)
                    )
                    TarjetaResumen(
                        titulo = "Pendientes",
                        valor = "$pendientesCount",
                        colorFondo = Color(0xFFD97706).copy(alpha = 0.12f),
                        colorTexto = Color(0xFFD97706),
                        modifier = Modifier.weight(1f)
                    )
                    TarjetaResumen(
                        titulo = "Urgentes",
                        valor = "$urgentesCount",
                        colorFondo = Color(0xFFDC2626).copy(alpha = 0.12f),
                        colorTexto = Color(0xFFDC2626),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Buscador
            item {
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    placeholder = { Text("Buscar materia, profesor o tarea...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // 3. Carrusel de Materias (Diseño limpio y cohesivo)
            item {
                Text(
                    text = "MIS MATERIAS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                if (materiasFiltradas.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = "No hay materias registradas. Toca '+ Materia' para crear la primera.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(materiasFiltradas, key = { _, m -> m.idMateria }) { index, materia ->
                            val acento = acentosMateria[index % acentosMateria.size]
                            val pendientesMateria = todasLasTareas.count {
                                it.idMateria == materia.idMateria && !it.completada
                            }

                            Card(
                                modifier = Modifier
                                    .width(185.dp)
                                    .height(158.dp)
                                    .clickable {
                                        viewModel.seleccionarMateria(materia)
                                        navController.navigate(AppScreens.SegundaPantalla.route)
                                    },
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.5.dp, acento.copy(alpha = 0.28f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(acento.copy(alpha = 0.05f))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Insignia con inicial
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(acento.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = materia.nombre.take(1).uppercase(),
                                                color = acento,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp
                                            )
                                        }

                                        Row {
                                            IconButton(
                                                onClick = {
                                                    materiaAEditar = materia
                                                    mostrarDialogoMateria = true
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Editar materia",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { viewModel.eliminarMateria(materia) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Eliminar materia",
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = materia.nombre,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = materia.profesor.ifBlank { "Sin profesor asignado" },
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Surface(
                                        color = acento.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "$pendientesMateria tareas pendientes",
                                            color = acento,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Tareas ordenadas por urgencia
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TAREAS POR URGENCIA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Toca para ver detalles",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (tareasFiltradas.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = "No hay tareas pendientes. Entra a una materia para agregar tareas.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(tareasFiltradas, key = { it.idTarea }) { tarea ->
                    val nombreMateria = materiasPorId[tarea.idMateria]?.nombre ?: "Materia"
                    TarjetaTareaItem(
                        tarea = tarea,
                        subtituloMateria = nombreMateria,
                        onClick = { tareaSeleccionada = tarea },
                        onToggleCompletada = { completado ->
                            viewModel.actualizarTarea(tarea.copy(completada = completado))
                        },
                        onEliminar = { viewModel.eliminarTarea(tarea) }
                    )
                }
            }
        }
    }

    // Modal para Crear o Editar Materia
    if (mostrarDialogoMateria) {
        var nombre by remember(materiaAEditar) { mutableStateOf(materiaAEditar?.nombre ?: "") }
        var profesor by remember(materiaAEditar) { mutableStateOf(materiaAEditar?.profesor ?: "") }
        var errorLocal by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoMateria = false },
            title = {
                Text(
                    text = if (materiaAEditar == null) "Nueva materia" else "Editar materia",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            errorLocal = null
                        },
                        label = { Text("Nombre de la materia *") },
                        singleLine = true,
                        isError = errorLocal != null,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = profesor,
                        onValueChange = { profesor = it },
                        label = { Text("Profesor (opcional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorLocal?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nombre.isBlank()) {
                            errorLocal = "Por favor escribe el nombre de la materia."
                        } else {
                            if (materiaAEditar == null) {
                                viewModel.agregarMateria(nombre, profesor)
                            } else {
                                viewModel.actualizarMateria(
                                    materiaAEditar!!.copy(nombre = nombre.trim(), profesor = profesor.trim())
                                )
                            }
                            mostrarDialogoMateria = false
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoMateria = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Modal de detalles de tarea
    tareaSeleccionada?.let { tarea ->
        val nombreMateria = materiasPorId[tarea.idMateria]?.nombre ?: "Sin materia"
        DialogoDetalleTarea(
            tarea = tarea,
            nombreMateria = nombreMateria,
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
}

// --- COMPONENTES COMPARTIDOS ---

@Composable
fun TarjetaResumen(
    titulo: String,
    valor: String,
    colorFondo: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = valor, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = colorTexto)
            Text(text = titulo, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = colorTexto)
        }
    }
}

fun colorUrgencia(nivel: Int): Color = when (nivel) {
    3 -> Color(0xFFDC2626)
    2 -> Color(0xFFD97706)
    else -> Color(0xFF059669)
}

fun textoUrgencia(nivel: Int): String = when (nivel) {
    3 -> "Urgente"
    2 -> "Media"
    else -> "Baja"
}

@Composable
fun TarjetaTareaItem(
    tarea: Tarea,
    subtituloMateria: String?,
    onClick: () -> Unit,
    onToggleCompletada: (Boolean) -> Unit,
    onEliminar: () -> Unit
) {
    val colorNivel = colorUrgencia(tarea.nivelUrgencia)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tarea.completada)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (tarea.completada) Color.Gray else colorNivel)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Checkbox(checked = tarea.completada, onCheckedChange = onToggleCompletada)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tarea.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textDecoration = if (tarea.completada) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (tarea.completada) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = colorNivel.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = textoUrgencia(tarea.nivelUrgencia),
                            color = colorNivel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (!subtituloMateria.isNullOrBlank()) {
                        Text(
                            text = subtituloMateria,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${tarea.fechaEntrega} (${tarea.horaEntrega}) • ${tarea.duracion}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar tarea",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun DialogoDetalleTarea(
    tarea: Tarea,
    nombreMateria: String,
    onDismiss: () -> Unit,
    onToggleCompletada: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorNivel = colorUrgencia(tarea.nivelUrgencia)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(colorNivel)
                    )
                    Text(text = tarea.titulo, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                }
                Text(
                    text = nombreMateria,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider()
                FilaDetalle("Urgencia", textoUrgencia(tarea.nivelUrgencia), colorNivel)
                FilaDetalle("Fecha límite", tarea.fechaEntrega)
                FilaDetalle("Hora límite", tarea.horaEntrega)
                FilaDetalle("Duración aprox.", tarea.duracion)
                FilaDetalle("Dificultad", tarea.dificultad)
                FilaDetalle("Estado", if (tarea.completada) "Completada" else "Pendiente")
                HorizontalDivider()
                Text(
                    text = "Detalles / Instrucciones",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = tarea.detalles.ifBlank { "Sin detalles adicionales." },
                    fontSize = 14.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onToggleCompletada) {
                Text(if (tarea.completada) "Marcar pendiente" else "Completar")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = onEliminar,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cerrar")
                }
            }
        }
    )
}

@Composable
private fun FilaDetalle(
    etiqueta: String,
    valor: String,
    colorValor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = etiqueta, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = valor, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorValor)
    }
}