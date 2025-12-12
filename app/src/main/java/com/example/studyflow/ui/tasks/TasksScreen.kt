package com.example.studyflow.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyflow.data.model.Task
import com.example.studyflow.data.model.TaskStatus
import com.example.studyflow.data.model.TaskPriority
import com.example.studyflow.data.repository.TaskRepository
import com.example.studyflow.data.repository.SubjectRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    taskRepository: TaskRepository,
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateBack: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("Todas") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddTask by remember { mutableStateOf(false) }
    var priorityFilter by remember { mutableStateOf<TaskPriority?>(null) }
    var statusFilter by remember { mutableStateOf<TaskStatus?>(null) }
    val scope = rememberCoroutineScope()
    
    var allTasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    
    LaunchedEffect(username) {
        taskRepository.getAllTasks(username).collect { tasks ->
            allTasks = tasks
        }
    }
    
    val filteredTasks = remember(allTasks, selectedFilter, searchQuery, priorityFilter, statusFilter) {
        var result = allTasks

        // Aplicar filtro de prioridad
        priorityFilter?.let { priority ->
            result = result.filter { it.priority == priority }
        }
        
        // Aplicar filtro de estado
        statusFilter?.let { status ->
            result = result.filter { it.status == status }
        }

        // Aplicar filtro de búsqueda
        if (searchQuery.isNotBlank()) {
            result = result.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.description?.contains(searchQuery, ignoreCase = true) == true
            }
        }

        // Aplicar filtro de estado
        when (selectedFilter) {
            "Pendientes" -> result = result.filter { it.status == TaskStatus.PENDING }
            "En progreso" -> result = result.filter { it.status == TaskStatus.IN_PROGRESS }
            "Completadas" -> result = result.filter { it.status == TaskStatus.COMPLETED }
            "Canceladas" -> result = result.filter { it.status == TaskStatus.CANCELLED }
            "Hoy" -> {
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val tomorrow = today + 24 * 60 * 60 * 1000
                result = result.filter {
                    it.dueDate != null && it.dueDate >= today && it.dueDate < tomorrow
                }
            }
        }

        result.sortedBy { it.dueDate ?: Long.MAX_VALUE }
    }
    
    if (showAddTask) {
        AddTaskScreen(
            taskRepository = taskRepository,
            subjectRepository = subjectRepository,
            username = username,
            onNavigateBack = {
                showAddTask = false
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Encabezado
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Assignment,
                    contentDescription = "Tareas",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Mis tareas",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Barra de búsqueda y botón de agregar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar tareas...") },
                    leadingIcon = { 
                        Icon(
                            Icons.Default.Search, 
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        ) 
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                
                // Botón para agregar nueva tarea
                FilledTonalButton(
                    onClick = { showAddTask = true },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        Icons.Default.Add, 
                        contentDescription = "Agregar tarea",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Filtros de estado
            Text(
                text = "Filtrar por estado:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            // Chips de filtro de estado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "Todas",
                    onClick = { selectedFilter = "Todas" },
                    label = { Text("Todas") },
                    leadingIcon = if (selectedFilter == "Todas") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = selectedFilter == "Pendientes",
                    onClick = { selectedFilter = "Pendientes" },
                    label = { Text("Pendientes") },
                    leadingIcon = if (selectedFilter == "Pendientes") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = selectedFilter == "En progreso",
                    onClick = { selectedFilter = "En progreso" },
                    label = { Text("En progreso") },
                    leadingIcon = if (selectedFilter == "En progreso") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = selectedFilter == "Completadas",
                    onClick = { selectedFilter = "Completadas" },
                    label = { Text("Completadas") },
                    leadingIcon = if (selectedFilter == "Completadas") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = selectedFilter == "Canceladas",
                    onClick = { selectedFilter = "Canceladas" },
                    label = { Text("Canceladas") },
                    leadingIcon = if (selectedFilter == "Canceladas") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Filtros de prioridad
            Text(
                text = "Filtrar por prioridad:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            // Chips de filtro de prioridad
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = priorityFilter == null,
                    onClick = { priorityFilter = null },
                    label = { Text("Todas") },
                    leadingIcon = if (priorityFilter == null) {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = priorityFilter == TaskPriority.LOW,
                    onClick = { priorityFilter = TaskPriority.LOW },
                    label = { Text("Baja") },
                    leadingIcon = if (priorityFilter == TaskPriority.LOW) {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = priorityFilter == TaskPriority.MEDIUM,
                    onClick = { priorityFilter = TaskPriority.MEDIUM },
                    label = { Text("Media") },
                    leadingIcon = if (priorityFilter == TaskPriority.MEDIUM) {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = priorityFilter == TaskPriority.HIGH,
                    onClick = { priorityFilter = TaskPriority.HIGH },
                    label = { Text("Alta") },
                    leadingIcon = if (priorityFilter == TaskPriority.HIGH) {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Filtros de fecha
            Text(
                text = "Filtrar por fecha:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            // Chips de filtro de fecha
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "Hoy",
                    onClick = { selectedFilter = "Hoy" },
                    label = { Text("Hoy") },
                    leadingIcon = if (selectedFilter == "Hoy") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                
                FilterChip(
                    selected = selectedFilter == "Esta semana",
                    onClick = { selectedFilter = "Esta semana" },
                    label = { Text("Esta semana") },
                    leadingIcon = if (selectedFilter == "Esta semana") {
                        { Icon(Icons.Default.Check, "", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Contador de tareas
            Text(
                text = "${filteredTasks.size} tareas encontradas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            // Lista de tareas
            if (filteredTasks.isEmpty()) {
                // Estado vacío
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = when {
                            selectedFilter != "Todas" || searchQuery.isNotBlank() || priorityFilter != null || statusFilter != null -> 
                                "No se encontraron tareas con los filtros seleccionados"
                            else -> "No hay tareas registradas"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    
                    if (selectedFilter != "Todas" || searchQuery.isNotBlank() || priorityFilter != null || statusFilter != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Intenta con otros filtros o crea una nueva tarea",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    if (allTasks.isEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showAddTask = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Crear mi primera tarea")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTasks) { task ->
                        var showDeleteDialog by remember { mutableStateOf(false) }
                        
                        // Diálogo de confirmación para eliminar
                        if (showDeleteDialog) {
                            AlertDialog(
                                onDismissRequest = { showDeleteDialog = false },
                                title = { 
                                    Text("Eliminar tarea") 
                                },
                                text = { 
                                    Text("¿Estás seguro de que deseas eliminar la tarea '${task.title}'?")
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                taskRepository.deleteTask(task)
                                                showDeleteDialog = false
                                            }
                                        }
                                    ) {
                                        Text(
                                            "Eliminar", 
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                dismissButton = {
                                    TextButton(
                                        onClick = { showDeleteDialog = false }
                                    ) {
                                        Text("Cancelar")
                                    }
                                }
                            )
                        }
                        
                        // Tarjeta de tarea
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Implementar edición de tarea
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                // Encabezado de la tarjeta (estado y acciones)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Estado de la tarea
                                    val (statusText, statusColor, statusBgColor) = when (task.status) {
                                        TaskStatus.PENDING -> Triple(
                                            "Pendiente",
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primaryContainer
                                        )
                                        TaskStatus.IN_PROGRESS -> Triple(
                                            "En progreso",
                                            MaterialTheme.colorScheme.secondary,
                                            MaterialTheme.colorScheme.secondaryContainer
                                        )
                                        TaskStatus.COMPLETED -> Triple(
                                            "Completada",
                                            MaterialTheme.colorScheme.tertiary,
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        )
                                        TaskStatus.CANCELLED -> Triple(
                                            "Cancelada",
                                            MaterialTheme.colorScheme.error,
                                            MaterialTheme.colorScheme.errorContainer
                                        )
                                    }
                                    
                                    // Badge de estado
                                    Box(
                                        modifier = Modifier
                                            .clip(MaterialTheme.shapes.small)
                                            .background(statusBgColor)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = statusText.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = statusColor,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            )
                                        )
                                    }
                                    
                                    // Menú de acciones
                                    Box {
                                        var showMenu by remember { mutableStateOf(false) }
                                        
                                        IconButton(
                                            onClick = { showMenu = true }
                                        ) {
                                            Icon(
                                                Icons.Default.MoreVert,
                                                contentDescription = "Más opciones",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        
                                        // Menú desplegable
                                        DropdownMenu(
                                            expanded = showMenu,
                                            onDismissRequest = { showMenu = false }
                                        ) {
                                            // Opción para marcar como completada
                                            if (task.status != TaskStatus.COMPLETED) {
                                                DropdownMenuItem(
                                                    text = { 
                                                        Text("Marcar como completada") 
                                                    },
                                                    onClick = {
                                                        scope.launch {
                                                            taskRepository.updateTask(
                                                                task.copy(status = TaskStatus.COMPLETED)
                                                            )
                                                        }
                                                        showMenu = false
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            Icons.Default.Check,
                                                            contentDescription = null
                                                        )
                                                    }
                                                )
                                            }
                                            
                                            // Opción para cancelar tarea
                                            if (task.status != TaskStatus.CANCELLED) {
                                                DropdownMenuItem(
                                                    text = { 
                                                        Text("Cancelar tarea") 
                                                    },
                                                    onClick = {
                                                        scope.launch {
                                                            taskRepository.updateTask(
                                                                task.copy(status = TaskStatus.CANCELLED)
                                                            )
                                                        }
                                                        showMenu = false
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            Icons.Default.Cancel,
                                                            contentDescription = null
                                                        )
                                                    }
                                                )
                                            }
                                            
                                            // Opción para eliminar
                                            DropdownMenuItem(
                                                text = { 
                                                    Text(
                                                        "Eliminar",
                                                        color = MaterialTheme.colorScheme.error
                                                    ) 
                                                },
                                                onClick = {
                                                    showDeleteDialog = true
                                                    showMenu = false
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Contenido principal de la tarea
                                Column {
                                    // Título de la tarea
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    
                                    // Descripción de la tarea (si existe)
                                    if (!task.description.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    
                                    // Fecha de vencimiento (si existe)
                                    task.dueDate?.let { dueDate ->
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Fecha de vencimiento",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Vence: ${SimpleDateFormat("EEEE d 'de' MMMM 'a las' HH:mm", Locale("es", "ES")).format(Date(dueDate))}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Espacio adicional al final de la lista
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
            
            // Botón de volver
            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Volver al menú principal")
            }
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    taskRepository: TaskRepository,
    username: String,
    onTaskClick: () -> Unit,
    onStatusChange: (TaskStatus) -> Unit
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val priorityColor = when (task.priority) {
        TaskPriority.HIGH -> MaterialTheme.colorScheme.error
        TaskPriority.MEDIUM -> MaterialTheme.colorScheme.primary
        TaskPriority.LOW -> MaterialTheme.colorScheme.secondary
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTaskClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                FilterChip(
                    selected = true,
                    onClick = { },
                    label = { 
                        Text(
                            text = task.priority.name,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = priorityColor.copy(alpha = 0.2f)
                    )
                )
            }
            
            if (task.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (task.dueDate != null) {
                        Text(
                            text = dateFormat.format(Date(task.dueDate)),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                
                AssistChip(
                    onClick = { 
                        val newStatus = when (task.status) {
                            TaskStatus.PENDING -> TaskStatus.IN_PROGRESS
                            TaskStatus.IN_PROGRESS -> TaskStatus.COMPLETED
                            TaskStatus.COMPLETED -> TaskStatus.PENDING
                            else -> TaskStatus.PENDING
                        }
                        onStatusChange(newStatus)
                    },
                    label = { Text(when (task.status) {
                        TaskStatus.PENDING -> "Pendiente"
                        TaskStatus.IN_PROGRESS -> "En progreso"
                        TaskStatus.COMPLETED -> "Completada"
                        else -> "Pendiente"
                    }) }
                )
            }
        }
    }
}
