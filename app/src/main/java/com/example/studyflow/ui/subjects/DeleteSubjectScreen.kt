package com.example.studyflow.ui.subjects

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import com.example.studyflow.data.model.Subject
import com.example.studyflow.data.repository.SubjectRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun DeleteSubjectScreen(
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateBack: () -> Unit
) {
    var subjects by remember { mutableStateOf<List<com.example.studyflow.data.model.Subject>>(emptyList()) }
    
    LaunchedEffect(username) {
        subjectRepository.getAllSubjects(username).collect { subjectsList ->
            subjects = subjectsList
        }
    }
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            errorMessage = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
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
                .padding(paddingValues)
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
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar Ramo",
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Eliminar Ramo",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (subjects.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No hay ramos para eliminar",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Selecciona el ramo a eliminar",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(subjects) { subject ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { 
                                                selectedSubjectId = subject.id
                                                showConfirmDialog = true
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selectedSubjectId == subject.id) 
                                                MaterialTheme.colorScheme.errorContainer 
                                            else 
                                                MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = subject.name,
                                                style = MaterialTheme.typography.titleLarge
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Sección: ${subject.section}", style = MaterialTheme.typography.bodyMedium)
                                            Text("Profesor: ${subject.professor}", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Volver")
                }
            }
        }
    }
    
    if (showConfirmDialog && selectedSubjectId != null) {
        val subject = subjects.find { it.id == selectedSubjectId }
        AlertDialog(
            onDismissRequest = { 
                showConfirmDialog = false
                selectedSubjectId = null
            },
            title = { Text("Confirmar eliminación") },
            text = { 
                Text("¿Estás seguro de que deseas eliminar el ramo \"${subject?.name}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                selectedSubjectId?.let { id ->
                                    subjectRepository.deleteSubjectById(id, username)
                                }
                                showConfirmDialog = false
                                selectedSubjectId = null
                                onNavigateBack()
                            } catch (e: Exception) {
                                errorMessage = "Error al eliminar ramo: ${e.message}"
                                showConfirmDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showConfirmDialog = false
                        selectedSubjectId = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
