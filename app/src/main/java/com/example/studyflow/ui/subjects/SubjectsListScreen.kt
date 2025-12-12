package com.example.studyflow.ui.subjects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import com.example.studyflow.data.model.Subject
import com.example.studyflow.data.repository.SubjectRepository
import kotlinx.coroutines.flow.collect

@Composable
fun SubjectsListScreen(
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateToSubjectDetail: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToAddSubject: () -> Unit,
    onNavigateToEditSubject: (Long) -> Unit,
    onNavigateToDeleteSubject: (Long) -> Unit
) {
    var subjects by remember { mutableStateOf<List<Subject>>(emptyList()) }
    
    LaunchedEffect(username) {
        subjectRepository.getAllSubjects(username).collect { subjectsList ->
            subjects = subjectsList
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Ramos",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Ramos",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onNavigateToAddSubject,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar ramo")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (subjects.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No hay ramos registrados",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Presiona 'Agregar ramo' para crear uno nuevo",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(subjects) { subject ->
                        SubjectCard(
                            subject = subject,
                            onSubjectClick = { onNavigateToSubjectDetail(subject.id.toString()) },
                            onEditClick = { onNavigateToEditSubject(subject.id) },
                            onDeleteClick = { onNavigateToDeleteSubject(subject.id) }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TextButton(onClick = onNavigateBack) {
                Text("Volver")
            }
        }
    }
}

@Composable
fun SubjectCard(
    subject: Subject,
    onSubjectClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSubjectClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sección: ${subject.section}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Profesor: ${subject.professor}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (subject.days.isNotEmpty()) {
                    Text(
                        text = "Días: ${subject.days}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Row {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, "Editar")
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, "Eliminar")
                }
            }
        }
    }
}
