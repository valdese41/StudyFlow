package com.example.studyflow.ui.pomodoro

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.studyflow.data.model.PomodoroSession
import com.example.studyflow.data.repository.PomodoroSessionRepository
import com.example.studyflow.data.repository.SubjectRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.launch
import java.util.*

enum class PomodoroState {
    IDLE, RUNNING, PAUSED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    pomodoroSessionRepository: PomodoroSessionRepository,
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateBack: () -> Unit
) {
    var remainingSeconds by remember { mutableStateOf(25 * 60) } // 25 minutos
    var pomodoroState by remember { mutableStateOf(PomodoroState.IDLE) }
    var sessionStartTime by remember { mutableStateOf<Long?>(null) }
    var pausedSeconds by remember { mutableStateOf(0L) }
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    var subjects by remember { mutableStateOf<List<com.example.studyflow.data.model.Subject>>(emptyList()) }
    
    LaunchedEffect(username) {
        subjectRepository.getAllSubjects(username).collect { subjectsList ->
            subjects = subjectsList
        }
    }

    LaunchedEffect(pomodoroState) {
        if (pomodoroState == PomodoroState.RUNNING) {
            while (remainingSeconds > 0 && pomodoroState == PomodoroState.RUNNING) {
                delay(1000)
                remainingSeconds--
            }
            if (remainingSeconds == 0) {
                // Finalizar automáticamente
                scope.launch {
                    sessionStartTime?.let { startTime ->
                        val actualSeconds = (25 * 60) - pausedSeconds
                        val session = PomodoroSession(
                            subjectId = selectedSubjectId,
                            durationMinutes = 25,
                            actualDurationSeconds = actualSeconds.toInt(),
                            startTime = startTime,
                            endTime = System.currentTimeMillis(),
                            username = username
                        )
                        pomodoroSessionRepository.insertSession(session)
                    }
                    pomodoroState = PomodoroState.IDLE
                    remainingSeconds = 25 * 60
                    sessionStartTime = null
                    pausedSeconds = 0
                    errorMessage = "¡Pomodoro completado!"
                }
            }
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
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Pomodoro",
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Pomodoro",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Reloj visual
                val ringColor = MaterialTheme.colorScheme.primary
                val textColor = MaterialTheme.colorScheme.onSurface
                val progress = 1f - (remainingSeconds.toFloat() / (25 * 60).toFloat())
                
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(220.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        val center = center
                        val radius = size.minDimension / 2 - 8f
                        
                        // Círculo de fondo
                        drawCircle(
                            color = ringColor.copy(alpha = 0.2f),
                            radius = radius,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                        )
                        
                        // Círculo de progreso
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f),
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2, radius * 2)
                        )
                    }
                    
                    val minutes = remainingSeconds / 60
                    val seconds = remainingSeconds % 60
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        style = MaterialTheme.typography.displayLarge,
                        color = textColor
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Selector de ramo
                if (subjects.isNotEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Ramo (opcional)", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            var expanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = subjects.find { it.id == selectedSubjectId }?.name ?: "Ninguno",
                                    onValueChange = {},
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
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (pomodoroState == PomodoroState.IDLE) {
                        Button(
                            onClick = {
                                pomodoroState = PomodoroState.RUNNING
                                sessionStartTime = System.currentTimeMillis()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Iniciar")
                        }
                    } else if (pomodoroState == PomodoroState.RUNNING) {
                        Button(
                            onClick = {
                                pomodoroState = PomodoroState.PAUSED
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.Pause, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pausar")
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        val startTime = sessionStartTime ?: return@launch
                                        val actualSeconds = (25 * 60) - remainingSeconds
                                        
                                        if (actualSeconds < 60) { // At least 1 minute to save
                                            errorMessage = "La sesión debe durar al menos 1 minuto"
                                            return@launch
                                        }
                                        
                                        val session = PomodoroSession(
                                            subjectId = selectedSubjectId,
                                            durationMinutes = 25,
                                            actualDurationSeconds = actualSeconds,
                                            startTime = startTime,
                                            endTime = System.currentTimeMillis(),
                                            username = username
                                        )
                                        
                                        pomodoroSessionRepository.insertSession(session)
                                        errorMessage = "Sesión guardada correctamente"
                                        
                                        // Reset the timer
                                        pomodoroState = PomodoroState.IDLE
                                        remainingSeconds = 25 * 60
                                        sessionStartTime = null
                                        pausedSeconds = 0
                                        
                                    } catch (e: Exception) {
                                        errorMessage = "Error al guardar la sesión: ${e.message}"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Finalizar y Guardar")
                        }
                    } else { // PAUSED
                        Button(
                            onClick = {
                                pomodoroState = PomodoroState.RUNNING
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reanudar")
                        }
                        Button(
                            onClick = {
                                pomodoroState = PomodoroState.IDLE
                                remainingSeconds = 25 * 60
                                sessionStartTime = null
                                pausedSeconds = 0
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reiniciar")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                TextButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Volver")
                }
            }
        }
    }
}
