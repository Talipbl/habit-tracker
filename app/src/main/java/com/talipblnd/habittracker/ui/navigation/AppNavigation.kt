package com.talipblnd.habittracker.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.achievements.AchievementsScreen
import com.talipblnd.habittracker.ui.components.HabitMessageBanner
import com.talipblnd.habittracker.ui.detail.HabitDetailScreen
import com.talipblnd.habittracker.ui.edit.EditHabitScreen
import com.talipblnd.habittracker.ui.feedback.rememberUserFeedback
import com.talipblnd.habittracker.ui.habits.HabitsScreen
import com.talipblnd.habittracker.ui.legal.LegalDocumentScreen
import com.talipblnd.habittracker.ui.legal.LegalDocumentType
import com.talipblnd.habittracker.ui.onboarding.OnboardingScreen
import com.talipblnd.habittracker.ui.rescue.RescueScreen
import com.talipblnd.habittracker.ui.settings.SettingsScreen
import com.talipblnd.habittracker.ui.settings.SettingsViewModel
import com.talipblnd.habittracker.ui.theme.HabitColors
import com.talipblnd.habittracker.ui.today.TodayScreen
import com.talipblnd.habittracker.ui.trophies.TrophyCelebrationHost

object Routes {
    const val ONBOARDING = "onboarding"
    const val TODAY = "today"
    const val HABITS = "habits"
    const val SETTINGS = "settings"
    const val LEGAL = "legal/{docType}"
    const val ACHIEVEMENTS = "achievements"
    const val EDIT = "edit?habitId={habitId}"
    const val DETAIL = "detail/{habitId}"
    const val RESCUE = "rescue/{habitId}"

    fun legal(type: LegalDocumentType): String = "legal/${type.routeArg}"

    fun edit(habitId: Long? = null): String =
        if (habitId == null) "edit?habitId=-1" else "edit?habitId=$habitId"

    fun detail(habitId: Long): String = "detail/$habitId"

    fun rescue(habitId: Long): String = "rescue/$habitId"
}

private data class TopLevel(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun AppNavigation(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val onboardingCompleted by settingsViewModel.onboardingCompleted.collectAsStateWithLifecycle()
    if (onboardingCompleted == null) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    val navController = rememberNavController()
    val topLevels = listOf(
        TopLevel(Routes.TODAY, R.string.nav_today, Icons.Outlined.Today),
        TopLevel(Routes.HABITS, R.string.nav_habits, Icons.Outlined.Checklist)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute == Routes.TODAY || currentRoute == Routes.HABITS
    val feedback = rememberUserFeedback()
    val message by feedback.message.collectAsStateWithLifecycle()
    val startDestination =
        if (onboardingCompleted == true) Routes.TODAY else Routes.ONBOARDING
    val isOnboarding = currentRoute == Routes.ONBOARDING ||
        (currentRoute == null && startDestination == Routes.ONBOARDING)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = {
                HabitMessageBanner(
                    message = message,
                    onDismiss = feedback::consume
                )
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isOnboarding) Modifier else Modifier.padding(padding)
                    )
                    .then(
                        if (showBottomBar) Modifier.padding(bottom = 88.dp) else Modifier
                    )
            ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onFinished = {
                            navController.navigate(Routes.TODAY) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        },
                        onOpenLegal = { type -> navController.navigate(Routes.legal(type)) }
                    )
                }
                composable(Routes.TODAY) {
                    TodayScreen(
                        onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenAchievements = { navController.navigate(Routes.ACHIEVEMENTS) },
                        onOpenRescue = { id -> navController.navigate(Routes.rescue(id)) }
                    )
                }
                composable(Routes.HABITS) {
                    HabitsScreen(
                        onEditHabit = { id -> navController.navigate(Routes.edit(id)) },
                        onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenLegal = { type -> navController.navigate(Routes.legal(type)) }
                    )
                }
                composable(
                    route = Routes.LEGAL,
                    arguments = listOf(navArgument("docType") { type = NavType.StringType })
                ) { entry ->
                    val docType = LegalDocumentType.fromRouteArg(
                        entry.arguments?.getString("docType")
                    )
                    LegalDocumentScreen(
                        documentType = docType,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.ACHIEVEMENTS) {
                    AchievementsScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Routes.EDIT,
                    arguments = listOf(
                        navArgument("habitId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) {
                    EditHabitScreen(
                        onDone = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Routes.DETAIL,
                    arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                ) {
                    HabitDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(Routes.edit(id)) },
                        onRescue = { id -> navController.navigate(Routes.rescue(id)) }
                    )
                }
                composable(
                    route = Routes.RESCUE,
                    arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                ) {
                    RescueScreen(
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() }
                    )
                }
            }
        }

        if (showBottomBar) {
            FloatingBottomMenu(
                topLevels = topLevels,
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onAdd = { navController.navigate(Routes.edit()) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        TrophyCelebrationHost()
    }
}

@Composable
private fun FloatingBottomMenu(
    topLevels: List<TopLevel>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 14.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            tonalElevation = 2.dp
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                topLevels.forEachIndexed { index, item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onNavigate(item.route) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(stringResource(item.labelRes)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HabitColors.Primary,
                            selectedTextColor = HabitColors.PrimaryDeep,
                            indicatorColor = HabitColors.PrimaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    if (index == 0) {
                        NavigationBarItem(
                            selected = false,
                            onClick = {},
                            enabled = false,
                            icon = { Box(Modifier.size(24.dp)) },
                            label = { Text("") }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(60.dp),
            shape = CircleShape,
            containerColor = HabitColors.Primary,
            contentColor = HabitColors.OnPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 10.dp,
                pressedElevation = 12.dp
            )
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = stringResource(R.string.add_habit),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
