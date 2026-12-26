package com.studyflow.planner.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.studyflow.planner.ui.StudyViewModel
import com.studyflow.planner.ui.components.ConfirmDialog
import com.studyflow.planner.ui.screens.HomeScreen
import com.studyflow.planner.ui.screens.ProfileScreen
import com.studyflow.planner.ui.screens.SubjectDetailScreen
import com.studyflow.planner.ui.screens.SubjectsScreen
import com.studyflow.planner.ui.screens.TaskFormScreen
import com.studyflow.planner.ui.screens.TasksScreen
import kotlinx.coroutines.launch

private data class TabDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    TabDestination("home", "Home", Icons.Filled.Home),
    TabDestination("tasks", "Tasks", Icons.Filled.Checklist),
    TabDestination("subjects", "Subjects", Icons.AutoMirrored.Filled.MenuBook),
    TabDestination("profile", "Profile", Icons.Filled.Person)
)

@Composable
fun StudyFlowRoot(viewModel: StudyViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route.orEmpty()
    val showBottomBar = !route.startsWith("task/")

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun openAdd(subject: String = "") {
        navController.navigate("task/add?subject=${Uri.encode(subject)}")
    }

    fun openEdit(taskId: String) {
        navController.navigate("task/edit/$taskId")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        val selected = when (tab.route) {
                            "subjects" -> route == "subjects" || route.startsWith("subjectDetail")
                            else -> route == tab.route
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home"
        ) {
            composable(
                route = "home",
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) }
            ) {
                HomeScreen(
                    viewModel = viewModel,
                    contentPadding = padding,
                    onAddTask = { openAdd() },
                    onEditTask = ::openEdit,
                    onDeleteTask = { pendingDeleteId = it }
                )
            }
            composable(
                route = "tasks",
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) }
            ) {
                TasksScreen(
                    viewModel = viewModel,
                    contentPadding = padding,
                    onAddTask = { openAdd() },
                    onEditTask = ::openEdit,
                    onDeleteTask = { pendingDeleteId = it }
                )
            }
            composable(
                route = "subjects",
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) }
            ) {
                SubjectsScreen(
                    viewModel = viewModel,
                    contentPadding = padding,
                    onOpenSubject = { name ->
                        navController.navigate("subjectDetail?name=${Uri.encode(name)}")
                    },
                    onMessage = ::showMessage
                )
            }
            composable(
                route = "profile",
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) }
            ) {
                ProfileScreen(
                    viewModel = viewModel,
                    contentPadding = padding,
                    onResetRequest = { showResetConfirm = true }
                )
            }
            composable(
                route = "subjectDetail?name={name}",
                arguments = listOf(navArgument("name") { type = NavType.StringType }),
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) }
            ) { entry ->
                val name = entry.arguments?.getString("name").orEmpty()
                SubjectDetailScreen(
                    viewModel = viewModel,
                    subjectName = name,
                    contentPadding = padding,
                    onBack = { navController.popBackStack() },
                    onEditTask = ::openEdit,
                    onDeleteTask = { pendingDeleteId = it },
                    onAddTask = { openAdd(name) }
                )
            }
            composable(
                route = "task/add?subject={subject}",
                arguments = listOf(
                    navArgument("subject") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                ),
                enterTransition = { slideInVertically(tween(280)) { it / 4 } + fadeIn(tween(220)) },
                popExitTransition = { slideOutVertically(tween(240)) { it / 4 } + fadeOut(tween(180)) }
            ) { entry ->
                val subject = entry.arguments?.getString("subject").orEmpty()
                TaskFormScreen(
                    viewModel = viewModel,
                    contentPadding = padding,
                    taskId = null,
                    initialSubject = subject,
                    onBack = { navController.popBackStack() },
                    onSaved = { message ->
                        navController.popBackStack()
                        showMessage(message)
                    }
                )
            }
            composable(
                route = "task/edit/{taskId}",
                arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
                enterTransition = { slideInVertically(tween(280)) { it / 4 } + fadeIn(tween(220)) },
                popExitTransition = { slideOutVertically(tween(240)) { it / 4 } + fadeOut(tween(180)) }
            ) { entry ->
                val taskId = entry.arguments?.getString("taskId").orEmpty()
                TaskFormScreen(
                    viewModel = viewModel,
                    contentPadding = padding,
                    taskId = taskId,
                    onBack = { navController.popBackStack() },
                    onSaved = { message ->
                        navController.popBackStack()
                        showMessage(message)
                    }
                )
            }
        }
    }

    pendingDeleteId?.let { taskId ->
        val task = tasks.firstOrNull { it.id == taskId }
        ConfirmDialog(
            title = "Delete task?",
            message = if (task == null) {
                "This task will be removed from this device."
            } else {
                "\"${task.title}\" will be removed from this device."
            },
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = {
                viewModel.deleteTask(taskId)
                pendingDeleteId = null
                showMessage("Task deleted")
            },
            onDismiss = { pendingDeleteId = null }
        )
    }

    if (showResetConfirm) {
        ConfirmDialog(
            title = "Reset all tasks?",
            message = "Every saved task will be permanently deleted from this device. Your subjects will stay.",
            confirmLabel = "Reset",
            destructive = true,
            onConfirm = {
                viewModel.resetTasks()
                showResetConfirm = false
                showMessage("All tasks were reset")
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}
