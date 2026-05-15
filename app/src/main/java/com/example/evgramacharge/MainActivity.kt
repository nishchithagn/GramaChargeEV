package com.example.evgramacharge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.evgramacharge.navigation.Screen
import com.example.evgramacharge.screens.*
import com.example.evgramacharge.ui.theme.ElectricBlue
import com.example.evgramacharge.ui.theme.EvGramachargeTheme
import com.example.evgramacharge.viewmodel.EVViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EvGramachargeTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val viewModel: EVViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var userRole by remember { mutableStateOf<String?>(null) } // "host" or "user"

    val showBottomBar = currentDestination?.route in listOf(
        Screen.UserHome.route,
        Screen.Calculator.route,
        Screen.Profile.route,
        Screen.HostDashboard.route
    )

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    if (userRole == "user") {
                        val items = listOf(
                            Triple("Points", Screen.UserHome.route, Icons.Default.EvStation),
                            Triple("Calc", Screen.Calculator.route, Icons.Default.Calculate),
                            Triple("Profile", Screen.Profile.route, Icons.Default.Person)
                        )
                        items.forEach { (label, route, icon) ->
                            NavigationBarItem(
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(label) },
                                selected = currentDestination?.hierarchy?.any { it.route == route } == true,
                                onClick = {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = ElectricBlue.copy(alpha = 0.1f)
                                )
                            )
                        }
                    } else if (userRole == "host") {
                        val items = listOf(
                            Triple("Dashboard", Screen.HostDashboard.route, Icons.Default.Dashboard),
                            Triple("Profile", Screen.Profile.route, Icons.Default.Person)
                        )
                        items.forEach { (label, route, icon) ->
                            NavigationBarItem(
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(label) },
                                selected = currentDestination?.hierarchy?.any { it.route == route } == true,
                                onClick = {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = ElectricBlue.copy(alpha = 0.1f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onNavigate = {
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.RoleSelection.route) {
                RoleSelectionScreen(
                    onHostSelected = {
                        userRole = "host"
                        navController.navigate(Screen.HostRegistration.route)
                    },
                    onUserSelected = {
                        userRole = "user"
                        navController.navigate(Screen.UserHome.route)
                    }
                )
            }
            composable(Screen.HostRegistration.route) {
                HostRegistrationScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(Screen.HostDashboard.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.HostDashboard.route) {
                HostDashboardScreen(viewModel = viewModel)
            }
            composable(Screen.UserHome.route) {
                UserHomeScreen(
                    viewModel = viewModel,
                    onReserve = { station ->
                        navController.navigate(Screen.Booking.createRoute(station.id))
                    }
                )
            }
            composable(Screen.Booking.route) { backStackEntry ->
                val stationId = backStackEntry.arguments?.getString("stationId") ?: ""
                BookingScreen(
                    stationId = stationId,
                    viewModel = viewModel,
                    onBookingConfirmed = {
                        navController.navigate(Screen.Success.route)
                    }
                )
            }
            composable(Screen.Success.route) {
                SuccessScreen(onContinue = {
                    navController.navigate(Screen.UserHome.route) {
                        popUpTo(Screen.UserHome.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Calculator.route) {
                CalculatorScreen()
            }
            composable(Screen.Profile.route) {
                ProfileScreen(viewModel = viewModel, onLogout = {
                    userRole = null
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(0)
                    }
                })
            }
        }
    }
}
