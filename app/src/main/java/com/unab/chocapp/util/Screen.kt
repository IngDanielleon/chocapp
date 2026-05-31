package com.unab.chocapp.util

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object CreateAccount : Screen("create_account")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object MyCrashes : Screen("my_crashes")
    object Documents : Screen("documents")
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object RegisterAccidentContext : Screen("register_accident_context")
    object RegisterAccidentPhotos : Screen("register_accident_photos")
    object EmergencySupport : Screen("emergency_support")
    object MaintenanceHistory : Screen("maintenance_history")
    object DocumentDetail : Screen("document_detail")
    object IncidentDetail : Screen("incident_detail")
    object ReportPreview : Screen("report_preview")
}
