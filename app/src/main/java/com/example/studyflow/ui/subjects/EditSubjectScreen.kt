package com.example.studyflow.ui.subjects

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import com.example.studyflow.data.model.Subject
import com.example.studyflow.data.repository.SubjectRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun EditSubjectScreen(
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
    var isEditing by remember { mutableStateOf(false) }
    
    if (isEditing && selectedSubjectId != null) {
        val subject = subjects.find { it.id == selectedSubjectId }
        if (subject != null) {
            EditSubjectForm(
                subject = subject,
                subjectRepository = subjectRepository,
                username = username,
                onNavigateBack = { 
                    isEditing = false
                    selectedSubjectId = null
                    onNavigateBack()
                }
            )
            return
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
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar Ramo",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Editar Ramo",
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
                            text = "No hay ramos para editar",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Selecciona el ramo a editar",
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
                                            isEditing = true
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedSubjectId == subject.id) 
                                            MaterialTheme.colorScheme.primaryContainer 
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

@Composable
fun EditSubjectForm(
    subject: Subject,
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateBack: () -> Unit
) {
    var subjectName by remember { mutableStateOf(subject.name) }
    var section by remember { mutableStateOf(subject.section) }
    var professor by remember { mutableStateOf(subject.professor) }
    var notes by remember { mutableStateOf(subject.notes) }
    var estimatedHours by remember { mutableStateOf(subject.estimatedHours.toString()) }
    var selectedDays by remember { 
        mutableStateOf(
            if (subject.days.isNotEmpty()) {
                subject.days.split(", ").toSet()
            } else {
                emptySet()
            }
        ) 
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val daysOfWeek = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    val daysFullNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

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
                Text(
                    text = "Editar Ramo",
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = subjectName,
                            onValueChange = { subjectName = it },
                            label = { Text("Nombre del ramo") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.MenuBook, null) },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = section,
                            onValueChange = { section = it },
                            label = { Text("Sección") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.MenuBook, null) },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = professor,
                            onValueChange = { professor = it },
                            label = { Text("Profesor") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notas (opcional)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = estimatedHours,
                            onValueChange = { 
                                if (it.isEmpty() || it.all { char -> char.isDigit() || char == '.' }) {
                                    estimatedHours = it
                                }
                            },
                            label = { Text("Horas estimadas (opcional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CalendarToday, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Días de la semana", style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                daysOfWeek.forEachIndexed { index, day ->
                                    val dayFullName = daysFullNames[index]
                                    val isSelected = selectedDays.contains(dayFullName)
                                    
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .clickable {
                                                    selectedDays = if (isSelected) {
                                                        selectedDays - dayFullName
                                                    } else {
                                                        selectedDays + dayFullName
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = day,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected)
                                                    MaterialTheme.colorScheme.onPrimary
                                                else
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (subjectName.isBlank()) {
                                    errorMessage = "El nombre del ramo es obligatorio"
                                    return@Button
                                }
                                if (section.isBlank()) {
                                    errorMessage = "La sección es obligatoria"
                                    return@Button
                                }
                                if (professor.isBlank()) {
                                    errorMessage = "El profesor es obligatorio"
                                    return@Button
                                }
                                
                                scope.launch {
                                    try {
                                        val daysString = selectedDays.sorted().joinToString(", ")
                                        val estimatedHoursValue = estimatedHours.toDoubleOrNull() ?: 0.0
                                        
                                        val updatedSubject = subject.copy(
                                            name = subjectName.trim(),
                                            section = section.trim(),
                                            professor = professor.trim(),
                                            days = daysString,
                                            notes = notes.trim(),
                                            estimatedHours = estimatedHoursValue
                                        )
                                        
                                        subjectRepository.updateSubject(updatedSubject)
                                        onNavigateBack()
                                    } catch (e: Exception) {
                                        errorMessage = "Error al actualizar ramo: ${e.message}"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar cambios")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancelar")
                }
            }
        }
    }
}
