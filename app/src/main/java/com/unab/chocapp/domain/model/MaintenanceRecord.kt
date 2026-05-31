package com.unab.chocapp.domain.model

/** Registro de mantenimiento vehicular. */
data class MaintenanceRecord(
    val id: String,
    val vehicleId: String = "",
    val maintenanceDate: String,    // "YYYY-MM-DD"  — la API usa maintenance_date, no date
    val type: MaintenanceType,
    val cost: Double? = null,
    val workshopName: String? = null,
    val currentMileage: Int? = null, // la API usa current_mileage
    val notes: String? = null,
    val nextDate: String? = null,
    val nextMileage: Int? = null
)

enum class MaintenanceType {
    ACEITE, FRENOS, LLANTAS, BATERIA,
    FILTROS, SUSPENSION, REVISION_GENERAL, OTRO
}
