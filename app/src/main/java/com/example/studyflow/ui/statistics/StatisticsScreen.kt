package com.example.studyflow.ui.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.studyflow.data.model.TaskPriority
import com.example.studyflow.data.repository.PomodoroSessionRepository
import com.example.studyflow.data.repository.TaskRepository
import com.example.studyflow.data.repository.SubjectRepository
import com.example.studyflow.data.model.TaskStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState

@Composable
fun StatisticsScreen(
    pomodoroSessionRepository: PomodoroSessionRepository,
    taskRepository: TaskRepository,
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateBack: () -> Unit
) {
    var subjects by remember { mutableStateOf<List<com.example.studyflow.data.model.Subject>>(emptyList()) }
    var tasks by remember { mutableStateOf<List<com.example.studyflow.data.model.Task>>(emptyList()) }
    
    // Estado para el seguimiento de tareas completadas por materia
    var completedTasksBySubject by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var totalTasksBySubject by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    
    // Estado para el tiempo de estudio por materia
    var timeBySubject by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    
    // Estadísticas generales
    var completedTasksCount by remember { mutableStateOf(0) }
    var totalTime by remember { mutableStateOf(0L) }
    var averageTime by remember { mutableStateOf(0.0) }
    
    // Fechas para filtrar
    val calendar = Calendar.getInstance()
    val today = calendar.timeInMillis
    calendar.add(Calendar.DAY_OF_MONTH, -7)
    val weekAgo = calendar.timeInMillis
    
    val scope = rememberCoroutineScope()
    
    // Formateador de fechas
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    
    // Add state to track last update
    var lastUpdate by remember { mutableStateOf(0L) }
    
    // Function to load data
    fun loadData() {
        scope.launch {
            try {
                // Load tasks and pomodoro sessions
                val allTasks = taskRepository.getAllTasks(username).first()
                val allSessions = pomodoroSessionRepository.getAllSessions(username).first()
                
                // Calculate completed tasks by subject
                val completedMap = mutableMapOf<String, Int>()
                val totalMap = mutableMapOf<String, Int>()
                
                subjects.forEach { subject ->
                    val subjectTasks = allTasks.filter { it.subjectId == subject.id }
                    val completed = subjectTasks.count { it.status == TaskStatus.COMPLETED }
                    completedMap[subject.name] = completed
                    totalMap[subject.name] = subjectTasks.size
                }
                completedTasksBySubject = completedMap
                totalTasksBySubject = totalMap
                
                // Calculate time by subject
                val timeMap = mutableMapOf<String, Long>()
                subjects.forEach { subject ->
                    val totalTimeBySubject = allSessions
                        .filter { it.subjectId == subject.id && it.endTime != null }
                        .sumOf { it.actualDurationSeconds.toLong() }
                    if (totalTimeBySubject > 0) {
                        timeMap[subject.name] = totalTimeBySubject
                    }
                }
                timeBySubject = timeMap
                
                // Calculate general statistics
                completedTasksCount = allTasks.count { it.status == TaskStatus.COMPLETED }
                totalTime = allSessions.sumOf { it.actualDurationSeconds.toLong() }
                
                val sessionsWithTime = allSessions.filter { it.actualDurationSeconds > 0 }
                averageTime = if (sessionsWithTime.isNotEmpty()) {
                    sessionsWithTime.map { it.actualDurationSeconds }.average()
                } else {
                    0.0
                }
                
                // Update last update time
                lastUpdate = System.currentTimeMillis()
                
            } catch (e: Exception) {
                // Handle error
                println("Error loading statistics: ${e.message}")
            }
        }
    }
    
    // Load data when screen is first shown
    LaunchedEffect(Unit) {
        // Cargar materias primero
        scope.launch {
            try {
                val loadedSubjects = subjectRepository.getAllSubjects(username).first()
                subjects = loadedSubjects
                // Luego cargar el resto de los datos
                loadData()
            } catch (e: Exception) {
                println("Error loading subjects: ${e.message}")
            }
        }
    }
    
    // Set up auto-refresh every 30 seconds
    DisposableEffect(Unit) {
        val job = scope.launch {
            while (true) {
                delay(30000) // 30 seconds
                loadData()
            }
        }
        
        onDispose {
            job.cancel()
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
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Estadísticas",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Estadísticas",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Resumen general
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Resumen General",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            StatRow("Tareas Completadas", "$completedTasksCount / ${tasks.size}")
                            StatRow("Tiempo Total", formatTime(totalTime))
                            StatRow("Promedio por Sesión", formatTime(averageTime.toLong()))
                        }
                    }
                }
                
                // Tiempo de estudio por materia
                item {
                    StatCard(
                        title = "Tiempo de Estudio por Materia",
                        icon = Icons.Default.Timer,
                        content = {
                            if (timeBySubject.isEmpty()) {
                                Text(
                                    text = "No hay datos de estudio registrados",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                timeBySubject.entries.sortedByDescending { it.value }.forEach { (subjectName, time) ->
                                    StatItem(
                                        title = subjectName,
                                        value = formatTime(time),
                                        progress = (time.toDouble() / (timeBySubject.values.maxOrNull() ?: 1).coerceAtLeast(1).toDouble()),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    )
                }
                
                // Tareas completadas por materia
                item {
                    StatCard(
                        title = "Tareas Completadas por Materia",
                        icon = Icons.Default.CheckCircle,
                        content = {
                            if (completedTasksBySubject.isEmpty()) {
                                Text(
                                    text = "No hay tareas registradas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                completedTasksBySubject.entries.sortedByDescending { it.value }.forEach { (subjectName, completed) ->
                                    val total = totalTasksBySubject[subjectName] ?: 1
                                    val progress = if (total > 0) completed.toDouble() / total else 0.0
                                    
                                    StatItem(
                                        title = subjectName,
                                        value = "$completed/${total}",
                                        progress = progress,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    )
                }
                
                // Resumen de tareas
                item {
                    StatCard(
                        title = "Resumen de Tareas",
                        icon = Icons.Default.CheckCircle,
                        content = {
                            if (tasks.isEmpty()) {
                                Text(
                                    text = "No hay tareas registradas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                val pendingCount = tasks.count { it.status == TaskStatus.PENDING }
                                val inProgressCount = tasks.count { it.status == TaskStatus.IN_PROGRESS }
                                val completedCount = tasks.count { it.status == TaskStatus.COMPLETED }
                                val totalCount = tasks.size
                                
                                StatItem(
                                    title = "Pendientes",
                                    value = "$pendingCount",
                                    progress = if (totalCount > 0) pendingCount.toDouble() / totalCount else 0.0,
                                    color = MaterialTheme.colorScheme.error
                                )
                                
                                StatItem(
                                    title = "En Progreso",
                                    value = "$inProgressCount",
                                    progress = if (totalCount > 0) inProgressCount.toDouble() / totalCount else 0.0,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                
                                StatItem(
                                    title = "Completadas",
                                    value = "$completedCount",
                                    progress = if (totalCount > 0) completedCount.toDouble() / totalCount else 0.0,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val completionRate = if (totalCount > 0) {
                                    (completedCount.toDouble() / totalCount) * 100
                                } else {
                                    0.0
                                }
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tasa de cumplimiento:",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${String.format("%.1f", completionRate)}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                }
                            }
                        }
                    )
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
fun StatCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            content()
        }
    }
}

@Composable
fun StatItem(
    title: String,
    value: String,
    progress: Double,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = color
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Barra de progreso
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.toFloat().coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.small)
                    .background(color)
            )
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}

fun formatTime(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format("%d:%02d", minutes, secs)
    }
}
