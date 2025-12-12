package com.example.studyflow.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.studyflow.ui.auth.LoginScreen
import com.example.studyflow.ui.auth.CreateUserScreen
import com.example.studyflow.ui.auth.ChangePasswordScreen
import com.example.studyflow.ui.home.HomeScreen
import com.example.studyflow.ui.subjects.SubjectsListScreen
import com.example.studyflow.ui.subjects.SubjectDetailScreen
import com.example.studyflow.ui.subjects.AddSubjectScreen
import com.example.studyflow.ui.subjects.EditSubjectScreen
import com.example.studyflow.ui.subjects.DeleteSubjectScreen
import com.example.studyflow.ui.tasks.TasksScreen
import com.example.studyflow.ui.calendar.CalendarScreen
import com.example.studyflow.ui.pomodoro.PomodoroScreen
import com.example.studyflow.ui.statistics.StatisticsScreen
import com.example.studyflow.ui.home.UserInfoScreen
import com.example.studyflow.ui.home.SettingsScreen
import com.example.studyflow.ui.qrscanner.QRScannerScreen
import com.example.studyflow.data.repository.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object CreateUser : Screen("create_user")
    object ChangePassword : Screen("change_password")
    object Home : Screen("home")
    object SubjectsList : Screen("subjects_list")
    object SubjectDetail : Screen("subject_detail/{subjectId}") {
        fun createRoute(subjectId: String) = "subject_detail/$subjectId"
    }
    object AddSubject : Screen("add_subject")
    object EditSubject : Screen("edit_subject")
    object DeleteSubject : Screen("delete_subject")
    object Tasks : Screen("tasks")
    object Calendar : Screen("calendar")
    object Pomodoro : Screen("pomodoro")
    object Statistics : Screen("statistics")
    object UserInfo : Screen("user_info")
    object Settings : Screen("settings")
    object QRScanner : Screen("qr_scanner")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    subjectRepository: SubjectRepository,
    taskRepository: TaskRepository,
    calendarBlockRepository: CalendarBlockRepository,
    pomodoroSessionRepository: PomodoroSessionRepository,
    attachmentRepository: AttachmentRepository,
    noteRepository: NoteRepository,
    onLogin: (String, String, (String?) -> Unit) -> Unit,
    onCreateUser: (String, String, (String?) -> Unit) -> Unit,
    onChangePassword: (String, String, String) -> Unit,
    onLogout: () -> Unit,
    currentUsername: String,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLogin = onLogin,
                onNavigateToCreateUser = {
                    navController.navigate(Screen.CreateUser.route)
                },
                onNavigateToChangePassword = {
                    navController.navigate(Screen.ChangePassword.route)
                }
            )
        }
        
        composable(Screen.CreateUser.route) {
            CreateUserScreen(
                onCreateUser = onCreateUser,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.ChangePassword.route) {
            ChangePasswordScreen(
                onChangePassword = onChangePassword,
                onNavigateBack = {
                    navController.popBackStack()
                },
                currentUsername = currentUsername
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                username = currentUsername,
                onLogout = onLogout,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                onNavigateToUserInfo = {
                    navController.navigate(Screen.UserInfo.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToQRScanner = {
                    navController.navigate(Screen.QRScanner.route)
                },
                onNavigateToSubjects = {
                    navController.navigate(Screen.SubjectsList.route)
                },
                onNavigateToTasks = {
                    navController.navigate(Screen.Tasks.route)
                },
                onNavigateToCalendar = {
                    navController.navigate(Screen.Calendar.route)
                },
                onNavigateToPomodoro = {
                    navController.navigate(Screen.Pomodoro.route)
                },
                onNavigateToStatistics = {
                    navController.navigate(Screen.Statistics.route)
                }
            )
        }
        
        composable(Screen.SubjectsList.route) {
            SubjectsListScreen(
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateToSubjectDetail = { subjectId ->
                    navController.navigate(Screen.SubjectDetail.createRoute(subjectId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddSubject = {
                    navController.navigate(Screen.AddSubject.route)
                },
                onNavigateToEditSubject = { subjectId ->
                    navController.navigate(Screen.EditSubject.route)
                },
                onNavigateToDeleteSubject = { subjectId ->
                    navController.navigate(Screen.DeleteSubject.route)
                }
            )
        }
        
        composable(Screen.SubjectDetail.route) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            SubjectDetailScreen(
                subjectId = subjectId,
                subjectRepository = subjectRepository,
                noteRepository = noteRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AddSubject.route) {
            AddSubjectScreen(
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.EditSubject.route) {
            EditSubjectScreen(
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.DeleteSubject.route) {
            DeleteSubjectScreen(
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Tasks.route) {
            TasksScreen(
                taskRepository = taskRepository,
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Calendar.route) {
            CalendarScreen(
                calendarBlockRepository = calendarBlockRepository,
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Pomodoro.route) {
            PomodoroScreen(
                pomodoroSessionRepository = pomodoroSessionRepository,
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Statistics.route) {
            StatisticsScreen(
                pomodoroSessionRepository = pomodoroSessionRepository,
                taskRepository = taskRepository,
                subjectRepository = subjectRepository,
                username = currentUsername,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.UserInfo.route) {
            UserInfoScreen(
                username = currentUsername,
                onNavigateToChangePassword = {
                    navController.navigate(Screen.ChangePassword.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                onLogout = onLogout,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.QRScanner.route) {
            com.example.studyflow.ui.qrscanner.QRScannerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onQRCodeScanned = { qrContent ->
                    // Handle the scanned QR code content
                    // For example, show a message or navigate to another screen
                    navController.previousBackStackEntry?.savedStateHandle?.set("qr_content", qrContent)
                    navController.popBackStack()
                }
            )
        }
    }
}

