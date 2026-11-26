package com.santiago.studytracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.santiago.studytracker.presentation.StudyViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerceraPantalla(viewModel: StudyViewModel) {
    val materias by viewModel.materias.collectAsState()
    val sesiones by viewModel.todasLasSesiones.collectAsState()

    // rememberSaveable conserva el cronómetro incluso si giras la pantalla
    var segundosRestantes by rememberSaveable { mutableIntStateOf(25 * 60) }
    var corriendo by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoSesion by remember { mutableStateOf(false) }

    LaunchedEffect(corriendo) {
        while (corriendo && segundosRestantes > 0) {
            delay(1000L)
            segundosRestantes--
        }
        if (segundosRestantes == 0) {
            corriendo = false
        }
    }

    val minutosTexto = String.format(
        Locale.getDefault(),
        "%02d:%02d",
        segundosRestantes / 60,
        segundosRestantes % 60
    )

    val materiasPorId = remember(materias) { materias.associateBy { it.idMateria } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Modo Enfoque", fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Temporizador y bitácora de estudio",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { mostrarDialogoSesion = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Registrar sesión") },
                text = { Text("Registrar sesión") },
                shape = RoundedCornerShape(18.dp)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "SESIÓN POMODORO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = minutosTexto,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { corriendo = !corriendo },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (corriendo) "Pausar" else "Iniciar")
                            }
                            OutlinedButton(
                                onClick = {
                                    corriendo = false
                                    segundosRestantes = 25 * 60
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reiniciar")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "HISTORIAL DE SESIONES (${sesiones.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (sesiones.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Aún no has registrado sesiones de estudio. Usa el botón '+ Registrar sesión'.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(sesiones, key = { it.idSesion }) { sesion ->
                    val nombreMateria = materiasPorId[sesion.idMateria]?.nombre ?: "Materia"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                                Text(sesion.tema, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = "$nombreMateria • ${sesion.minutos} min • ${sesion.fecha}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.eliminarSesion(sesion) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar sesión",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoSesion) {
        var tema by remember { mutableStateOf("") }
        var minutosTextoInput by remember { mutableStateOf("25") }
        var materiaSeleccionadaId by remember {
            mutableIntStateOf(materias.firstOrNull()?.idMateria ?: 0)
        }
        var errorLocal by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoSesion = false },
            title = { Text("Registrar sesión de estudio", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (materias.isEmpty()) {
                        Text(
                            text = "Primero crea al menos una materia en la pantalla de Inicio.",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text("Selecciona la materia:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            materias.take(3).forEach { mat ->
                                FilterChip(
                                    selected = materiaSeleccionadaId == mat.idMateria,
                                    onClick = { materiaSeleccionadaId = mat.idMateria },
                                    label = { Text(mat.nombre, fontSize = 11.sp) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = tema,
                            onValueChange = { tema = it; errorLocal = null },
                            label = { Text("Tema estudiado *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = minutosTextoInput,
                            onValueChange = { minutosTextoInput = it; errorLocal = null },
                            label = { Text("Duración en minutos *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        errorLocal?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = materias.isNotEmpty(),
                    onClick = {
                        val mins = minutosTextoInput.toIntOrNull() ?: 0
                        if (tema.isBlank() || mins <= 0) {
                            errorLocal = "Ingresa un tema y minutos válidos (ej. 30)."
                        } else {
                            viewModel.agregarSesion(tema, mins, materiaSeleccionadaId)
                            mostrarDialogoSesion = false
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoSesion = false }) { Text("Cancelar") }
            }
        )
    }
}