package com.santiago.studytracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.santiago.studytracker.presentation.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuartaPantalla(viewModel: StudyViewModel) {
    val materias by viewModel.materias.collectAsState()
    val tareas by viewModel.todasLasTareas.collectAsState()
    val sesiones by viewModel.todasLasSesiones.collectAsState()

    val completadas = tareas.count { it.completada }
    val totalTareas = tareas.size
    val progresoGeneral = if (totalTareas > 0) completadas.toFloat() / totalTareas else 0f
    val minutosTotales = sesiones.sumOf { it.minutos }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Progreso Académico", fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Rendimiento por materia y cumplimiento",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Cumplimiento general de tareas", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$completadas de $totalTareas tareas completadas (${(progresoGeneral * 100).toInt()}%)",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progresoGeneral },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tiempo total estudiado: $minutosTotales minutos",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Text(
                    text = "DESGLOSE POR MATERIA",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(materias, key = { it.idMateria }) { materia ->
                val tareasMat = tareas.filter { it.idMateria == materia.idMateria }
                val compMat = tareasMat.count { it.completada }
                val minsMat = sesiones.filter { it.idMateria == materia.idMateria }.sumOf { it.minutos }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(materia.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tareas: $compMat / ${tareasMat.size} completadas  •  Estudio: $minsMat min",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}