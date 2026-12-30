package com.nongnghiepviet.tranviet.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import com.nongnghiepviet.tranviet.presentation.common.PythonIcon
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.presentation.screens.breeding.detail.BreedingDetailScreen
import com.nongnghiepviet.tranviet.presentation.screens.breeding.form.BreedingFormScreen
import com.nongnghiepviet.tranviet.presentation.screens.breeding.history.BreedingHistoryScreen
import com.nongnghiepviet.tranviet.presentation.screens.breeding.list.BreedingListScreen
import com.nongnghiepviet.tranviet.presentation.screens.enclosure.detail.EnclosureDetailScreen
import com.nongnghiepviet.tranviet.presentation.screens.enclosure.form.EnclosureFormScreen
import com.nongnghiepviet.tranviet.presentation.screens.enclosure.history.EnclosureHistoryScreen
import com.nongnghiepviet.tranviet.presentation.screens.enclosure.list.EnclosureListScreen
import com.nongnghiepviet.tranviet.presentation.screens.encyclopedia.EncyclopediaScreen
import com.nongnghiepviet.tranviet.presentation.screens.finance.OperationsHubScreen
import com.nongnghiepviet.tranviet.presentation.screens.home.HomeScreen
import com.nongnghiepviet.tranviet.presentation.screens.onboarding.OnboardingScreen
import com.nongnghiepviet.tranviet.presentation.screens.python.detail.PythonDetailScreen
import com.nongnghiepviet.tranviet.presentation.screens.python.form.PythonFormScreen
import com.nongnghiepviet.tranviet.presentation.screens.python.history.PythonHistoryScreen
import com.nongnghiepviet.tranviet.presentation.screens.python.list.PythonListScreen
import com.nongnghiepviet.tranviet.presentation.screens.schedule.ScheduleScreen
import com.nongnghiepviet.tranviet.presentation.screens.search.GlobalSearchScreen
import com.nongnghiepviet.tranviet.presentation.screens.settings.AboutScreen
import com.nongnghiepviet.tranviet.presentation.screens.settings.PrivacyPolicyScreen
import com.nongnghiepviet.tranviet.presentation.screens.settings.SettingsScreen
import com.nongnghiepviet.tranviet.presentation.screens.splash.SplashScreen
import com.nongnghiepviet.tranviet.presentation.screens.statistics.StatisticsScreen

private data class BottomTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun TranVietNavGraph(
    pendingScheduleCount: Int
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomTabs = listOf(
        BottomTab(Routes.Home.route, R.string.nav_home, Icons.Rounded.Home),
        BottomTab(Routes.PythonList.route, R.string.nav_pythons, PythonIcon),
        BottomTab(Routes.Schedule.route, R.string.nav_schedule, Icons.Rounded.CalendarMonth),
        BottomTab(Routes.Operations.route, R.string.nav_operations, Icons.Rounded.Inventory2),
        BottomTab(Routes.Statistics.route, R.string.nav_statistics, Icons.Rounded.BarChart)
    )
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    tonalElevation = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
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
                            icon = {
                                if (tab.route == Routes.Schedule.route && pendingScheduleCount > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text(pendingScheduleCount.coerceAtMost(99).toString()) } }
                                    ) {
                                        Icon(tab.icon, contentDescription = stringResource(tab.labelRes))
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = stringResource(tab.labelRes))
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Splash.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(260)
                ) + fadeIn(tween(220))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(260)
                ) + fadeOut(tween(180))
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(260)
                ) + fadeIn(tween(220))
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(260)
                ) + fadeOut(tween(180))
            }
        ) {
            composable(Routes.Splash.route) {
                SplashScreen(
                    onNavigateHome = {
                        navController.navigate(Routes.Home.route) {
                            popUpTo(Routes.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateOnboarding = {
                        navController.navigate(Routes.Onboarding.route) {
                            popUpTo(Routes.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.Onboarding.route) {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(Routes.Home.route) {
                            popUpTo(Routes.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.Home.route) {
                HomeScreen(
                    onOpenPythons = { navController.navigate(Routes.PythonList.route) },
                    onAddPython = { navController.navigate(Routes.PythonForm.create()) },
                    onOpenEnclosures = { navController.navigate(Routes.EnclosureList.route) },
                    onAddEnclosure = { navController.navigate(Routes.EnclosureForm.create()) },
                    onOpenBreeding = { navController.navigate(Routes.BreedingList.route) },
                    onAddBreeding = { navController.navigate(Routes.BreedingForm.create()) },
                    onOpenOperations = { navController.navigate(Routes.Operations.route) },
                    onOpenSchedule = { navController.navigate(Routes.Schedule.route) },
                    onOpenEncyclopedia = { navController.navigate(Routes.Encyclopedia.route) },
                    onOpenSearch = { navController.navigate(Routes.GlobalSearch.route) },
                    onOpenSettings = { navController.navigate(Routes.Settings.route) }
                )
            }

            // Module A: Pythons (4 screens)
            composable(Routes.PythonList.route) {
                PythonListScreen(
                    onOpenDetail = { id -> navController.navigate(Routes.PythonDetail.create(id)) },
                    onAddNew = { navController.navigate(Routes.PythonForm.create()) }
                )
            }
            composable(
                route = Routes.PythonDetail.route,
                arguments = listOf(navArgument("pythonId") { type = NavType.LongType })
            ) {
                PythonDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.PythonForm.create(id)) },
                    onOpenHistory = { id -> navController.navigate(Routes.PythonHistory.create(id)) }
                )
            }
            composable(
                route = Routes.PythonForm.route,
                arguments = listOf(navArgument("pythonId") { type = NavType.LongType; defaultValue = 0L })
            ) {
                PythonFormScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.PythonHistory.route,
                arguments = listOf(navArgument("pythonId") { type = NavType.LongType })
            ) {
                PythonHistoryScreen(onBack = { navController.popBackStack() })
            }

            // Module B: Enclosures (4 screens)
            composable(Routes.EnclosureList.route) {
                EnclosureListScreen(
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { id -> navController.navigate(Routes.EnclosureDetail.create(id)) },
                    onAddNew = { navController.navigate(Routes.EnclosureForm.create()) }
                )
            }
            composable(
                route = Routes.EnclosureDetail.route,
                arguments = listOf(navArgument("enclosureId") { type = NavType.LongType })
            ) {
                EnclosureDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.EnclosureForm.create(id)) },
                    onOpenHistory = { id -> navController.navigate(Routes.EnclosureHistory.create(id)) },
                    onOpenPython = { id -> navController.navigate(Routes.PythonDetail.create(id)) }
                )
            }
            composable(
                route = Routes.EnclosureForm.route,
                arguments = listOf(navArgument("enclosureId") { type = NavType.LongType; defaultValue = 0L })
            ) {
                EnclosureFormScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.EnclosureHistory.route,
                arguments = listOf(navArgument("enclosureId") { type = NavType.LongType })
            ) {
                EnclosureHistoryScreen(onBack = { navController.popBackStack() })
            }

            // Module C: Breeding (4 screens)
            composable(Routes.BreedingList.route) {
                BreedingListScreen(
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { id -> navController.navigate(Routes.BreedingDetail.create(id)) },
                    onAddNew = { navController.navigate(Routes.BreedingForm.create()) }
                )
            }
            composable(
                route = Routes.BreedingDetail.route,
                arguments = listOf(navArgument("batchId") { type = NavType.LongType })
            ) {
                BreedingDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.BreedingForm.create(id)) },
                    onOpenHistory = { id -> navController.navigate(Routes.BreedingHistory.create(id)) }
                )
            }
            composable(
                route = Routes.BreedingForm.route,
                arguments = listOf(navArgument("batchId") { type = NavType.LongType; defaultValue = 0L })
            ) {
                BreedingFormScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.BreedingHistory.route,
                arguments = listOf(navArgument("batchId") { type = NavType.LongType })
            ) {
                BreedingHistoryScreen(onBack = { navController.popBackStack() })
            }

            // Special Modules
            composable(Routes.Schedule.route) { ScheduleScreen() }
            composable(Routes.Operations.route) { OperationsHubScreen() }
            composable(Routes.Statistics.route) { StatisticsScreen() }
            composable(Routes.Encyclopedia.route) {
                EncyclopediaScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.GlobalSearch.route) {
                GlobalSearchScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPython = { id -> navController.navigate(Routes.PythonDetail.create(id)) },
                    onOpenEnclosure = { id -> navController.navigate(Routes.EnclosureDetail.create(id)) },
                    onOpenBreeding = { id -> navController.navigate(Routes.BreedingDetail.create(id)) },
                    onOpenOperations = { navController.navigate(Routes.Operations.route) },
                    onOpenSchedule = { navController.navigate(Routes.Schedule.route) }
                )
            }
            composable(Routes.Settings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenAbout = { navController.navigate(Routes.About.route) },
                    onOpenPrivacy = { navController.navigate(Routes.PrivacyPolicy.route) }
                )
            }
            composable(Routes.About.route) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.PrivacyPolicy.route) {
                PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

