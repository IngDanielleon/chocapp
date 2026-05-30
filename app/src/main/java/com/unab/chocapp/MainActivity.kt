package com.unab.chocapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.repository.ChocRepositoryImpl
import com.unab.chocapp.domain.usecase.GetVehiclesUseCase
import com.unab.chocapp.ui.screens.*
import com.unab.chocapp.ui.theme.ChocappTheme
import com.unab.chocapp.ui.viewmodel.DashboardViewModel
import com.unab.chocapp.ui.viewmodel.ViewModelFactory
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Manual DI setup
        val retrofit = Retrofit.Builder()
            .baseUrl(ChocAppApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(ChocAppApi::class.java)
        val repository = ChocRepositoryImpl(api)
        val getVehiclesUseCase = GetVehiclesUseCase(repository)
        val viewModelFactory = ViewModelFactory(getVehiclesUseCase)

        setContent {
            ChocappTheme {
                ChocAppNavHost(viewModelFactory)
            }
        }
    }
}

@Composable
fun ChocAppNavHost(viewModelFactory: ViewModelProvider.Factory) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onTimeout = {
                navController.navigate("onboarding") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("onboarding") {
            OnboardingScreen(onFinish = {
                navController.navigate("dashboard") {
                    popUpTo("onboarding") { inclusive = true }
                }
            })
        }
        composable("dashboard") {
            val viewModel: DashboardViewModel = viewModel(factory = viewModelFactory)
            DashboardScreen(
                viewModel = viewModel,
                onReportClick = { navController.navigate("register_accident") }
            )
        }
        composable("register_accident") {
            RegisterAccidentScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("emergency_support") {
            EmergencySupportScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
