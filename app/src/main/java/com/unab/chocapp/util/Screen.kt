package com.unab.chocapp.util

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object RegisterAccident : Screen("register_accident")
    object EmergencySupport : Screen("emergency_support")
}
