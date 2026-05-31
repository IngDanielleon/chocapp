package com.unab.chocapp.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.unab.chocapp.ui.viewmodel.AuthViewModel
import com.unab.chocapp.ui.viewmodel.DashboardViewModel
import com.unab.chocapp.ui.viewmodel.IncidentViewModel
import com.unab.chocapp.util.Screen

@Composable
fun MainScreen(
    dashboardViewModel: DashboardViewModel,
    incidentViewModel: IncidentViewModel,
    authViewModel: AuthViewModel,
    globalNavController: NavController
) {
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavBar(navController = bottomNavController) }
    ) { padding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel           = dashboardViewModel,
                    onReportClick       = { globalNavController.navigate(Screen.RegisterAccidentContext.route) },
                    onEmergencyClick    = { globalNavController.navigate(Screen.EmergencySupport.route) },
                    onSeeAllDocuments   = { bottomNavController.navigate(Screen.Documents.route) },
                    onIncidentClick     = { globalNavController.navigate(Screen.IncidentDetail.route) },
                    onNotificationsClick = { globalNavController.navigate(Screen.Notifications.route) }
                )
            }
            composable(Screen.MyCrashes.route) {
                MyCrashesScreen(
                    incidentViewModel = incidentViewModel,
                    onIncidentClick   = { globalNavController.navigate(Screen.IncidentDetail.route) },
                    onEmergencyClick  = { globalNavController.navigate(Screen.EmergencySupport.route) }
                )
            }
            composable(Screen.Documents.route) {
                DocumentsScreen(
                    onDocumentClick = { globalNavController.navigate(Screen.DocumentDetail.route) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        authViewModel.logout()
                        globalNavController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).shadow(8.dp),
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            NavigationItem("Inicio",      Screen.Dashboard.route,  Icons.Default.Home),
            NavigationItem("Mis choques", Screen.MyCrashes.route,  Icons.Default.CarCrash),
            NavigationItem("Documentos",  Screen.Documents.route,  Icons.Default.Description),
            NavigationItem("Perfil",      Screen.Profile.route,    Icons.Default.Person)
        )
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor    = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
                )
            )
        }
    }
}

data class NavigationItem(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
