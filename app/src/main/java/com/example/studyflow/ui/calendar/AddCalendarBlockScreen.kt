package com.example.studyflow.ui.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import com.example.studyflow.data.model.CalendarBlock
import com.example.studyflow.data.repository.CalendarBlockRepository
import com.example.studyflow.data.repository.SubjectRepository
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCalendarBlockScreen(
    calendarBlockRepository: CalendarBlockRepository,
    subjectRepository: SubjectRepository,
    username: String,
    selectedDate: Date?,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }
    var startDate by remember { mutableStateOf<Date?>(selectedDate) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    var subjects by remember { mutableStateOf<List<com.example.studyflow.data.model.Subject>>(emptyList()) }
    
    LaunchedEffect(username) {
        subjectRepository.getAllSubjects(username).collect { subjectsList ->
            subjects = subjectsList
        }
    }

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
                    text = "Agregar Bloque",
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Título *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Descripción") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Ramo (opcional)
                        if (subjects.isNotEmpty()) {
                            var expanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = subjects.find { it.id == selectedSubjectId }?.name ?: "Ninguno",
                                    onValueChange = {},
                                    label = { Text("Ramo (opcional)") },
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Ninguno") },
                                        onClick = {
                                            selectedSubjectId = null
                                            expanded = false
                                        }
                                    )
                                    subjects.forEach { subject ->
                                        DropdownMenuItem(
                                            text = { Text(subject.name) },
                                            onClick = {
                                                selectedSubjectId = subject.id
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Fecha y hora de inicio
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Inicio", style = MaterialTheme.typography.labelLarge)
                            TextButton(onClick = {
                                // Por ahora usar la fecha actual
                                val cal = Calendar.getInstance()
                                if (startDate != null) {
                                    cal.time = startDate
                                }
                                startDate = cal.time
                            }) {
                                Text(
                                    if (startDate != null) 
                                        java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(startDate!!)
                                    else 
                                        "Seleccionar"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Fecha y hora de fin
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Fin", style = MaterialTheme.typography.labelLarge)
                            TextButton(onClick = {
                                val cal = Calendar.getInstance()
                                if (endDate != null) {
                                    cal.time = endDate
                                } else if (startDate != null) {
                                    cal.time = startDate
                                    cal.add(Calendar.HOUR, 1)
                                }
                                endDate = cal.time
                            }) {
                                Text(
                                    if (endDate != null) 
                                        java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(endDate!!)
                                    else 
                                        "Seleccionar"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (title.isBlank()) {
                                    errorMessage = "El título es obligatorio"
                                    return@Button
                                }
                                if (startDate == null || endDate == null) {
                                    errorMessage = "Debes seleccionar fecha y hora de inicio y fin"
                                    return@Button
                                }
                                if (endDate!!.before(startDate) || endDate == startDate) {
                                    errorMessage = "La fecha de fin debe ser posterior a la de inicio"
                                    return@Button
                                }
                                
                                scope.launch {
                                    try {
                                        val block = CalendarBlock(
                                            subjectId = selectedSubjectId,
                                            title = title.trim(),
                                            description = description.trim(),
                                            startTime = startDate!!.time,
                                            endTime = endDate!!.time,
                                            username = username
                                        )
                                        
                                        calendarBlockRepository.insertBlock(block)
                                        onNavigateBack()
                                    } catch (e: Exception) {
                                        errorMessage = "Error al agregar bloque: ${e.message}"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Agregar bloque")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancelar")
                }
            }
        }
    }
}

