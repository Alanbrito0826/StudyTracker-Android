package com.santiago.studytracker.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun MateriaScreen(viewModel: StudyViewModel = hiltViewModel()) {
    val materias by viewModel.materias.collectAsState()
    var textoMateria by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        OutlinedTextField(
            value = textoMateria,
            onValueChange = { textoMateria = it },
            label = { Text("Nombre de la materia") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (textoMateria.isNotBlank()) {
                    viewModel.agregarMateria(textoMateria, "")
                    textoMateria = ""
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Guardar en Base de Datos")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text("Materias Guardadas:", style = MaterialTheme.typography.titleMedium)

        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
            items(materias) { materia ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        text = materia.nombre,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}