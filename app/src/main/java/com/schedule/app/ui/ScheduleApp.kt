package com.schedule.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.schedule.app.R
import com.schedule.app.data.auth.AuthTokenStore
import com.schedule.app.ui.screens.CategoryManagementScreen
import com.schedule.app.ui.screens.CalendarScreen
import com.schedule.app.ui.screens.ProfileScreen
import com.schedule.app.ui.screens.QuadrantScreen
import com.schedule.app.ui.screens.StatsScreen
import com.schedule.app.ui.screens.TaskEditorScreen
import com.schedule.app.ui.screens.TodoScreen
import com.schedule.app.ui.theme.ScheduleTheme
import com.schedule.app.ui.theme.ThemeMode
import com.schedule.app.ui.theme.DayTraceShapes

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: @Composable (Boolean) -> Unit,
    val accentColor: Color
)

@Composable
fun ScheduleApp(
    authTokenStore: AuthTokenStore,
    requestedTaskId: String? = null,
    onRequestedTaskHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.System) }
    val destinations = listOf(
        TopLevelDestination(
            route = "todo",
            label = stringResource(R.string.nav_todo),
            icon = { selected -> Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
            accentColor = Color(0xFFD8E0E4)
        ),
        TopLevelDestination(
            route = "calendar",
            label = stringResource(R.string.nav_calendar),
            icon = { selected -> Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = if (selected) Color(0xFF9CAF9C) else MaterialTheme.colorScheme.onSurfaceVariant) },
            accentColor = Color(0xFFD8E0D8)
        ),
        TopLevelDestination(
            route = "quadrant",
            label = stringResource(R.string.nav_quadrant),
            icon = { selected -> Icon(Icons.Outlined.Dashboard, contentDescription = null, tint = if (selected) Color(0xFF8FA3B0) else MaterialTheme.colorScheme.onSurfaceVariant) },
            accentColor = Color(0xFFD8E0E4)
        ),
        TopLevelDestination(
            route = "stats",
            label = stringResource(R.string.nav_stats),
            icon = { selected -> Icon(Icons.Outlined.BarChart, contentDescription = null, tint = if (selected) Color(0xFFC9ADA7) else MaterialTheme.colorScheme.onSurfaceVariant) },
            accentColor = Color(0xFFEADDD9)
        ),
        TopLevelDestination(
            route = "profile",
            label = stringResource(R.string.nav_profile),
            icon = { selected -> Icon(Icons.Outlined.Person, contentDescription = null, tint = if (selected) Color(0xFFA8B4BC) else MaterialTheme.colorScheme.onSurfaceVariant) },
            accentColor = Color(0xFFD8DEE2)
        )
    )

    ScheduleTheme(themeMode = themeMode) {
        LaunchedEffect(requestedTaskId) {
            requestedTaskId?.takeIf { it.isNotBlank() }?.let { taskId ->
                navController.navigate("task-editor?taskId=$taskId") {
                    launchSingleTop = true
                }
                onRequestedTaskHandled()
            }
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                if (currentRoute in destinations.map { it.route }) {
                    CandyBottomBar(
                        destinations = destinations,
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "todo",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("todo") {
                    TodoScreen(
                        onOpenTaskEditor = { taskId ->
                            val route = if (taskId.isNullOrBlank()) "task-editor" else "task-editor?taskId=$taskId"
                            navController.navigate(route)
                        },
                        onOpenCategoryManagement = { navController.navigate("categories") },
                        authTokenStore = authTokenStore
                    )
                }
                composable("calendar") {
                    CalendarScreen(
                        onOpenTaskEditor = { date -> navController.navigate("task-editor?date=$date") },
                        onOpenExistingTask = { taskId -> navController.navigate("task-editor?taskId=$taskId") },
                        authTokenStore = authTokenStore
                    )
                }
                composable("quadrant") {
                    QuadrantScreen(
                        onOpenQuadrantCreate = { important, urgent ->
                            navController.navigate("task-editor?importance=$important&urgency=$urgent")
                        },
                        onOpenTaskEditor = { taskId ->
                            if (!taskId.isNullOrBlank()) {
                                navController.navigate("task-editor?taskId=$taskId")
                            }
                        },
                        authTokenStore = authTokenStore
                    )
                }
                composable("stats") {
                    StatsScreen()
                }
                composable("profile") {
                    ProfileScreen(
                        authTokenStore = authTokenStore,
                        themeMode = themeMode,
                        onThemeModeChange = { themeMode = it }
                    )
                }
                composable(
                    route = "task-editor?taskId={taskId}&date={date}&importance={importance}&urgency={urgency}",
                    arguments = listOf(
                        navArgument("taskId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("date") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("importance") {
                            type = NavType.IntType
                            defaultValue = 0
                        },
                        navArgument("urgency") {
                            type = NavType.IntType
                            defaultValue = 0
                        }
                    )
                ) { backStackEntry ->
                    TaskEditorScreen(
                        authTokenStore = authTokenStore,
                        taskId = backStackEntry.arguments?.getString("taskId"),
                        defaultDate = backStackEntry.arguments?.getString("date"),
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("categories") {
                    CategoryManagementScreen(
                        authTokenStore = authTokenStore,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun CandyBottomBar(
    destinations: List<TopLevelDestination>,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .shadow(6.dp, shape = DayTraceShapes.Navigation, clip = false),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = DayTraceShapes.Navigation
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
        ) {
            destinations.forEach { destination ->
                val selected = currentRoute == destination.route
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 58.dp),
                    onClick = { onNavigate(destination.route) },
                    color = if (selected) destination.accentColor.copy(alpha = 0.86f) else Color.Transparent,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                    ) {
                        destination.icon(selected)
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
