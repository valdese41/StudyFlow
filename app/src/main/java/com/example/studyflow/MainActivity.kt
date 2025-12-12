package com.example.studyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.studyflow.data.SessionManager
import com.example.studyflow.data.UserRepository
import com.example.studyflow.data.UserRepository.AuthResult
import com.example.studyflow.data.database.DatabaseModule
import com.example.studyflow.data.repository.*
import com.example.studyflow.navigation.NavGraph
import com.example.studyflow.navigation.Screen
import com.example.studyflow.ui.theme.StudyFlowTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var userRepository: UserRepository
    private lateinit var database: com.example.studyflow.data.database.StudyFlowDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager(applicationContext)
        userRepository = UserRepository(applicationContext)
        database = DatabaseModule.getDatabase(applicationContext)
        
        enableEdgeToEdge()
        setContent {
            StudyFlowApp(
                sessionManager = sessionManager,
                userRepository = userRepository,
                database = database
            )
        }
    }
}

@Composable
fun StudyFlowApp(
    sessionManager: SessionManager,
    userRepository: UserRepository,
    database: com.example.studyflow.data.database.StudyFlowDatabase
) {
    // Inicializar repositorios
    val subjectRepository = remember { SubjectRepository(database.subjectDao()) }
    val taskRepository = remember { TaskRepository(database.taskDao()) }
    val calendarBlockRepository = remember { CalendarBlockRepository(database.calendarBlockDao()) }
    val pomodoroSessionRepository = remember { PomodoroSessionRepository(database.pomodoroSessionDao()) }
    val attachmentRepository = remember { AttachmentRepository(database.attachmentDao()) }
    val noteRepository = remember { NoteRepository(database.noteDao()) }
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    var darkModeEnabled by remember { mutableStateOf<Boolean?>(null) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentUsername by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    
    // Verifica si hay sesion
    LaunchedEffect(Unit) {
        try {
            val initialLoginState = sessionManager.isLoggedInFlow.first()
            isLoggedIn = initialLoginState
            if (initialLoginState) {
                currentUsername = sessionManager.getUsername() ?: ""
            }
        } catch (e: Exception) {
            isLoggedIn = false
        } finally {
            isLoading = false
        }
    }
    
    // Navega a Home si hay sesion guardada y el NavHost ya esta listo
    LaunchedEffect(isLoading, isLoggedIn, currentUsername) {
        if (!isLoading && isLoggedIn && currentUsername.isNotEmpty()) {
            kotlinx.coroutines.delay(100)
            try {
                val currentRoute = navController.currentDestination?.route
                if (currentRoute != Screen.Home.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            } catch (e: Exception) {
                // Ignora errores de navegacion
            }
        }
    }
    
    StudyFlowTheme(darkTheme = darkModeEnabled ?: androidx.compose.foundation.isSystemInDarkTheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // Mostrar pantalla de carga mientras se verifica la sesion
            if (isLoading) {
                return@Surface
            }
            
            NavGraph(
                navController = navController,
                subjectRepository = subjectRepository,
                taskRepository = taskRepository,
                calendarBlockRepository = calendarBlockRepository,
                pomodoroSessionRepository = pomodoroSessionRepository,
                attachmentRepository = attachmentRepository,
                noteRepository = noteRepository,
                onLogin = { username, password, onError ->
            scope.launch {
                when (val result = userRepository.verifyUser(username, password)) {
                    is AuthResult.Success -> {
                        sessionManager.saveSession(username, password)
                        currentUsername = username
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                    is AuthResult.Error -> {
                        onError(result.message)
                    }
                }
            }
        },
        onCreateUser = { username, password, onError ->
            scope.launch {
                when (val result = userRepository.createUser(username, password)) {
                    is AuthResult.Success -> {
                        sessionManager.saveSession(username, password)
                        currentUsername = username
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                    is AuthResult.Error -> {
                        onError(result.message)
                    }
                }
            }
        },
        onChangePassword = { username, oldPassword, newPassword ->
            scope.launch {
                val result = userRepository.updatePassword(username, oldPassword, newPassword)
                when (result) {
                    is AuthResult.Success -> {
                    sessionManager.saveSession(username, newPassword)
                    }
                    is AuthResult.Error -> {
                        // El error se mostrará en la pantalla si es necesario
                    }
                }
            }
        },
        onLogout = {
            scope.launch {
                sessionManager.clearSession()
                currentUsername = ""
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            }
        },
        currentUsername = currentUsername,
        isDarkMode = darkModeEnabled ?: androidx.compose.foundation.isSystemInDarkTheme(),
        onToggleDarkMode = { enabled -> darkModeEnabled = enabled }
            )
        }
    }
}