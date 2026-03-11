package com.example.taskmanagerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskmanagerapp.data.Task
import com.example.taskmanagerapp.data.TaskDatabase
import com.example.taskmanagerapp.data.TaskRepository
import com.example.taskmanagerapp.navigation.Screen
import com.example.taskmanagerapp.ui.screens.AddEditTaskScreen
import com.example.taskmanagerapp.ui.screens.FilteredTasksScreen
import com.example.taskmanagerapp.ui.screens.ManageTasksScreen
import com.example.taskmanagerapp.ui.screens.TaskListScreen
import com.example.taskmanagerapp.ui.theme.TaskManagerAppTheme
import com.example.taskmanagerapp.viewmodel.TaskUiState
import com.example.taskmanagerapp.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TaskDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())
        val viewModelFactory = TaskViewModel.Factory(repository)

        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }
            TaskManagerAppTheme(darkTheme = isDarkTheme) {
                TaskManagerApp(
                    viewModelFactory = viewModelFactory,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskManagerApp(
    viewModelFactory: TaskViewModel.Factory,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val taskViewModel: TaskViewModel = viewModel(factory = viewModelFactory)
    val uiState by taskViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Track whether we are on a sub-screen (Add/Edit/Filtered)
    var isOnSubScreen by rememberSaveable { mutableStateOf(false) }

    // Drawer state
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isOnSubScreen,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp))

                // All Tasks
                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.all_tasks)) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        // Navigate back to main screen
                        navController.popBackStack(Screen.TaskList.route, inclusive = false)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                // Completed Tasks
                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.completed_tasks)) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Screen.CompletedTasks.route) {
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                // Pending Tasks
                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.PendingActions,
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.pending_tasks)) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Screen.PendingTasks.route) {
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                if (!isOnSubScreen) {
                    MediumTopAppBar(
                        title = { Text(stringResource(R.string.app_title)) },
                        navigationIcon = {
                            IconButton(onClick = {
                                scope.launch { drawerState.open() }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = stringResource(R.string.menu)
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = onToggleTheme) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = stringResource(R.string.toggle_theme)
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                        colors = TopAppBarDefaults.mediumTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            scrolledContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (!isOnSubScreen) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.List,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(R.string.tab_tasks)) }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(R.string.tab_manage)) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.TaskList.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.TaskList.route) {
                    isOnSubScreen = false
                    when (selectedTab) {
                        0 -> {
                            TaskListScreen(
                                uiState = uiState,
                                onAddTaskClick = {
                                    navController.navigate(Screen.AddTask.route)
                                },
                                onEditTaskClick = { task ->
                                    navController.navigate(Screen.EditTask.createRoute(task.taskId))
                                },
                                onDeleteTask = { task ->
                                    taskViewModel.deleteTask(task)
                                },
                                onUndoDelete = { task ->
                                    taskViewModel.insertTask(task)
                                },
                                onToggleCompleted = { task ->
                                    taskViewModel.updateTask(task.copy(isCompleted = !task.isCompleted))
                                }
                            )
                        }
                        1 -> {
                            ManageTasksScreen(
                                uiState = uiState,
                                onDeleteSelected = { ids ->
                                    taskViewModel.deleteTasksByIds(ids)
                                },
                                onUndoDeleteSelected = { tasks ->
                                    tasks.forEach { taskViewModel.insertTask(it) }
                                }
                            )
                        }
                    }
                }
                composable(Screen.AddTask.route) {
                    isOnSubScreen = true
                    AddEditTaskScreen(
                        existingTask = null,
                        onSaveTask = { task ->
                            taskViewModel.insertTask(task)
                        },
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
                composable(
                    route = Screen.EditTask.route,
                    arguments = listOf(navArgument("taskId") { type = NavType.IntType })
                ) { backStackEntry ->
                    isOnSubScreen = true
                    val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                    val currentTasks = when (val state = uiState) {
                        is TaskUiState.Success -> state.tasks
                        else -> emptyList()
                    }
                    val taskToEdit = currentTasks.find { it.taskId == taskId }

                    AddEditTaskScreen(
                        existingTask = taskToEdit,
                        onSaveTask = { task ->
                            taskViewModel.updateTask(task)
                        },
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
                // Completed Tasks screen
                composable(Screen.CompletedTasks.route) {
                    isOnSubScreen = true
                    FilteredTasksScreen(
                        uiState = uiState,
                        showCompleted = true,
                        onNavigateBack = { navController.popBackStack() },
                        onEditTaskClick = { task ->
                            navController.navigate(Screen.EditTask.createRoute(task.taskId))
                        },
                        onDeleteTask = { task ->
                            taskViewModel.deleteTask(task)
                        },
                        onToggleCompleted = { task ->
                            taskViewModel.updateTask(task.copy(isCompleted = !task.isCompleted))
                        }
                    )
                }
                // Pending Tasks screen
                composable(Screen.PendingTasks.route) {
                    isOnSubScreen = true
                    FilteredTasksScreen(
                        uiState = uiState,
                        showCompleted = false,
                        onNavigateBack = { navController.popBackStack() },
                        onEditTaskClick = { task ->
                            navController.navigate(Screen.EditTask.createRoute(task.taskId))
                        },
                        onDeleteTask = { task ->
                            taskViewModel.deleteTask(task)
                        },
                        onToggleCompleted = { task ->
                            taskViewModel.updateTask(task.copy(isCompleted = !task.isCompleted))
                        }
                    )
                }
            }
        }
    }
}