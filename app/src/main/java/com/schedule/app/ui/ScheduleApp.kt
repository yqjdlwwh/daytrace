package com.schedule.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.schedule.app.ui.screens.CategoryManagementScreen
import com.schedule.app.ui.screens.CalendarScreen
import com.schedule.app.ui.screens.ProfileScreen
import com.schedule.app.ui.screens.QuadrantScreen
import com.schedule.app.ui.screens.StatsScreen
import com.schedule.app.ui.screens.TaskEditorScreen
import com.schedule.app.ui.screens.TodoScreen
import com.schedule.app.ui.theme.ScheduleTheme
import com.schedule.app.ui.theme.ThemeMode

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: @Composable (Boolean) -> Unit,
    val accentColor: Color
)

@Composable
fun ScheduleApp() {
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
                        onOpenCategoryManagement = { navController.navigate("categories") }
                    )
                }
                composable("calendar") {
                    CalendarScreen(
                        onOpenTaskEditor = { date -> navController.navigate("task-editor?date=$date") },
                        onOpenExistingTask = { taskId -> navController.navigate("task-editor?taskId=$taskId") }
                    )
                }
                composable("quadrant") {
                    QuadrantScreen(
                        onOpenQuadrantCreate = { important, urgent ->
                            navController.navigate("task-editor?importance=$important&urgency=$urgent")
                        }
                    )
                }
                composable("stats") {
                    StatsScreen()
                }
                composable("profile") {
                    ProfileScreen(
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
                        taskId = backStackEntry.arguments?.getString("taskId"),
                        defaultDate = backStackEntry.arguments?.getString("date"),
                        defaultImportanceLevel = backStackEntry.arguments?.getInt("importance") ?: 0,
                        defaultUrgencyLevel = backStackEntry.arguments?.getInt("urgency") ?: 0,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("categories") {
                    CategoryManagementScreen(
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
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(18.dp, shape = RoundedCornerShape(30.dp), clip = false),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        shape = RoundedCornerShape(30.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            destinations.forEach { destination ->
                val selected = currentRoute == destination.route
                Surface(
                    modifier = Modifier.width(68.dp),
                    onClick = { onNavigate(destination.route) },
                    color = if (selected) destination.accentColor else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                destination.icon(selected)
                            }
                        }
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
