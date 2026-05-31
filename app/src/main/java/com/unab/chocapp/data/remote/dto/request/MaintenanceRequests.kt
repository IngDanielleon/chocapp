package com.unab.chocapp.data.remote.dto.request

data class CreateMaintenanceRequest(
    val maintenanceDate: String,    // "YYYY-MM-DD"  — la API usa maintenance_date
    val type: String,               // Valor del enum MaintenanceType
    val cost: Double? = null,
    val workshopName: String? = null,
    val currentMileage: Int? = null,
    val notes: String? = null,
    val nextDate: String? = null,
    val nextMileage: Int? = null
)
