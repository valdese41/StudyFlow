package com.example.studyflow.ui.calendar

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyflow.data.model.CalendarBlock
import com.example.studyflow.data.repository.CalendarBlockRepository
import com.example.studyflow.data.repository.SubjectRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    calendarBlockRepository: CalendarBlockRepository,
    subjectRepository: SubjectRepository,
    username: String,
    onNavigateBack: () -> Unit
) {
    var currentDateTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var showAddBlock by remember { mutableStateOf(false) }
    var selectedDay by remember { mutableStateOf<Date?>(null) }
    val scope = rememberCoroutineScope()
    
    // Configuración de fechas
    val currentDate = Calendar.getInstance().apply { timeInMillis = currentDateTimestamp }
    val currentDay = currentDate.get(Calendar.DAY_OF_MONTH)
    val currentMonth = currentDate.get(Calendar.MONTH)
    val currentYear = currentDate.get(Calendar.YEAR)
    
    // Formateador de fechas
    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
    val dayOfWeekFormat = SimpleDateFormat("EE", Locale("es", "ES"))
    
    // Obtener bloques del calendario
    var calendarBlocks by remember { mutableStateOf<List<CalendarBlock>>(emptyList()) }
    
    // Calcular rango del mes para obtener bloques
    val calendar = Calendar.getInstance().apply {
        timeInMillis = currentDateTimestamp
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    
    val monthStart = calendar.timeInMillis
    
    // Ir al último día del mes
    calendar.add(Calendar.MONTH, 1)
    calendar.add(Calendar.DAY_OF_MONTH, -1)
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)
    
    val monthEnd = calendar.timeInMillis
    
    // Cargar bloques del mes actual
    LaunchedEffect(monthStart, monthEnd, username) {
        calendarBlockRepository.getBlocksByDateRange(
            startDate = monthStart,
            endDate = monthEnd,
            username = username
        ).collect { blocks ->
            calendarBlocks = blocks
        }
    }
    
    // Navegación entre meses
    fun navigateToPreviousMonth() {
        val newCalendar = Calendar.getInstance().apply {
            timeInMillis = currentDateTimestamp
            add(Calendar.MONTH, -1)
        }
        currentDateTimestamp = newCalendar.timeInMillis
    }
    
    fun navigateToNextMonth() {
        val newCalendar = Calendar.getInstance().apply {
            timeInMillis = currentDateTimestamp
            add(Calendar.MONTH, 1)
        }
        currentDateTimestamp = newCalendar.timeInMillis
    }
    
    // Obtener el primer día del mes
    val calendarForMonth = Calendar.getInstance().apply {
        timeInMillis = currentDateTimestamp
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = (calendarForMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Ajuste para que la semana empiece en lunes
    val daysInMonth = calendarForMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val monthNames = arrayOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )
    val dayNames = arrayOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    
    // Generar la cuadrícula de días del mes
    val days = List(6 * 7) { index ->
        if (index < firstDayOfWeek || index >= firstDayOfWeek + daysInMonth) null
        else index - firstDayOfWeek + 1
    }
    
    // Mostrar la pantalla de agregar evento si es necesario
    if (showAddBlock) {
        AddCalendarBlockScreen(
            calendarBlockRepository = calendarBlockRepository,
            subjectRepository = subjectRepository,
            username = username,
            selectedDate = selectedDay ?: Date(),
            onNavigateBack = {
                showAddBlock = false
                selectedDay = null
            }
        )
        return
    }
    
    // Interfaz principal del calendario
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendario") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Encabezado con mes y año
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navigateToPreviousMonth() }) {
                    Icon(Icons.Default.ArrowBack, "Mes anterior")
                }
                
                Text(
                    text = "${monthNames[currentMonth].replaceFirstChar { it.uppercase() }} $currentYear",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                IconButton(onClick = { navigateToNextMonth() }) {
                    Icon(Icons.Default.ArrowForward, "Mes siguiente")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Días de la semana
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayNames.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Cuadrícula de días
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.height(300.dp)
            ) {
                items(days.size) { index ->
                    val day = days[index]
                    val isCurrentDay = day == currentDay && 
                                     currentMonth == Calendar.getInstance().get(Calendar.MONTH) &&
                                     currentYear == Calendar.getInstance().get(Calendar.YEAR)
                    
                    val dayDate = day?.let { dayNumber ->
                        Calendar.getInstance().apply {
                            timeInMillis = currentDateTimestamp
                            set(Calendar.DAY_OF_MONTH, dayNumber)
                        }.time
                    }
                    
                    val hasEvents = dayDate?.let { date ->
                        calendarBlocks.any { block ->
                            val blockDate = Calendar.getInstance().apply { timeInMillis = block.startTime }
                            val selectedDate = Calendar.getInstance().apply { time = date }
                             
                            blockDate.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                            blockDate.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                            blockDate.get(Calendar.DAY_OF_MONTH) == selectedDate.get(Calendar.DAY_OF_MONTH)
                        }
                    } ?: false
                    
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCurrentDay) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .clickable(
                                enabled = day != null,
                                onClick = {
                                    dayDate?.let { date ->
                                        selectedDay = date
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = day?.toString() ?: "",
                                color = when {
                                    isCurrentDay -> MaterialTheme.colorScheme.onPrimaryContainer
                                    day == null -> Color.Transparent
                                    else -> MaterialTheme.colorScheme.onBackground
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                             
                            if (hasEvents && day != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Eventos del día seleccionado
            selectedDay?.let { date ->
                val dateFormat = SimpleDateFormat("EEEE d 'de' MMMM", Locale("es", "ES"))
                val selectedDateStr = dateFormat.format(date).replaceFirstChar { it.uppercase() }
                
                val dayEvents = calendarBlocks.filter { block ->
                    val blockDate = Calendar.getInstance().apply { timeInMillis = block.startTime }
                    val selectedDate = Calendar.getInstance().apply { time = date }
                     
                    blockDate.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                    blockDate.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                    blockDate.get(Calendar.DAY_OF_MONTH) == selectedDate.get(Calendar.DAY_OF_MONTH)
                }
                
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = selectedDateStr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.weight(1f))
                        
                        TextButton(
                            onClick = { showAddBlock = true },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Agregar evento",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (dayEvents.isEmpty()) {
                        Text(
                            text = "No hay eventos programados para este día",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(200.dp)
                        ) {
                            items(dayEvents) { event ->
                                var showDeleteDialog by remember { mutableStateOf(false) }
                                 
                                // Diálogo de confirmación para eliminar
                                if (showDeleteDialog) {
                                    AlertDialog(
                                        onDismissRequest = { showDeleteDialog = false },
                                        title = { Text("Eliminar evento") },
                                        text = { Text("¿Estás seguro de que deseas eliminar este evento?") },
                                        confirmButton = {
                                            TextButton(
                                                onClick = {
                                                    scope.launch {
                                                        calendarBlockRepository.deleteBlock(event)
                                                        showDeleteDialog = false
                                                    }
                                                }
                                            ) {
                                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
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
                                 
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { /* TODO: Implementar edición */ }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = event.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                             
                                            IconButton(
                                                onClick = { showDeleteDialog = true },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Eliminar evento",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                         
                                        if (!event.description.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = event.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                         
                                        Spacer(modifier = Modifier.height(8.dp))
                                         
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Hora",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = SimpleDateFormat("HH:mm", Locale.getDefault())
                                                    .format(Date(event.startTime)),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } ?: run {
                // Si no hay día seleccionado
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Selecciona un día para ver o agregar eventos",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarBlockCard(block: CalendarBlock) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val startTime = dateFormat.format(Date(block.startTime))
    val endTime = dateFormat.format(Date(block.endTime))
    
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = block.title,
                style = MaterialTheme.typography.titleMedium
            )
            if (block.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = block.description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$startTime - $endTime",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
