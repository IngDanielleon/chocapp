package com.unab.chocapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.unab.chocapp.di.AppModule
import com.unab.chocapp.ui.screens.*
import com.unab.chocapp.ui.theme.ChocappTheme
import com.unab.chocapp.ui.viewmodel.AuthViewModel
import com.unab.chocapp.ui.viewmodel.DashboardViewModel
import com.unab.chocapp.ui.viewmodel.IncidentViewModel
import com.unab.chocapp.util.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChocappTheme {
                ChocAppNavHost()
            }
        }
    }
}

@Composable
fun ChocAppNavHost() {
    val navController = rememberNavController()
    val module = AppModule.instance
    val context = LocalContext.current

    // ViewModels compartidos con sus factories
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(module.loginUseCase, module.registerUseCase, module.logoutUseCase)
    )
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(module.getVehiclesUseCase, module.getIncidentsUseCase)
    )
    val incidentViewModel: IncidentViewModel = viewModel(
        factory = IncidentViewModel.Factory(module.createIncidentUseCase, module.getIncidentsUseCase, context)
    )

    val slideSpec = tween<IntOffset>(400)

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, slideSpec) +
                    fadeIn(tween(400))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, slideSpec) +
                    fadeOut(tween(400))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, slideSpec) +
                    fadeIn(tween(400))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, slideSpec) +
                    fadeOut(tween(400))
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onTimeout = { isLoggedIn ->
                val dest = if (isLoggedIn) "main_shell" else Screen.Login.route
                navController.navigate(dest) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel       = authViewModel,
                onLoginSuccess  = {
                    navController.navigate("main_shell") {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Screen.CreateAccount.route) }
            )
        }

        composable(Screen.CreateAccount.route) {
            CreateAccountScreen(
                viewModel        = authViewModel,
                onBack           = { navController.popBackStack() },
                onAccountCreated = {
                    navController.navigate("main_shell") {
                        popUpTo(Screen.CreateAccount.route) { inclusive = true }
                    }
                },
                onLoginClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.CreateAccount.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(onFinish = {
                navController.navigate("main_shell") {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }

        composable("main_shell") {
            MainScreen(
                dashboardViewModel  = dashboardViewModel,
                globalNavController = navController,
                incidentViewModel   = incidentViewModel,
                authViewModel       = authViewModel
            )
        }

        composable(Screen.RegisterAccidentContext.route) {
            val dashState by dashboardViewModel.uiState.collectAsState()
            RegisterAccidentContextScreen(
                incidentViewModel = incidentViewModel,
                vehicles          = dashState.vehicles,
                onBack            = { navController.popBackStack() },
                onNext            = { navController.navigate(Screen.RegisterAccidentPhotos.route) }
            )
        }

        composable(Screen.RegisterAccidentPhotos.route) {
            RegisterAccidentPhotosScreen(
                incidentViewModel = incidentViewModel,
                onBack            = { navController.popBackStack() },
                onNext            = { navController.navigate(Screen.ReportPreview.route) }
            )
        }

        composable(Screen.ReportPreview.route) {
            ReportPreviewScreen(
                incidentViewModel = incidentViewModel,
                onBack            = { navController.popBackStack() },
                onSubmitSuccess   = {
                    navController.navigate("main_shell") {
                        popUpTo("main_shell") { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.EmergencySupport.route) {
            EmergencySupportScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.MaintenanceHistory.route) {
            MaintenanceHistoryScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.DocumentDetail.route) {
            DocumentDetailScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.IncidentDetail.route) {
            IncidentDetailScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
    }
}
