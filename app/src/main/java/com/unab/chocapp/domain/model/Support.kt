package com.unab.chocapp.domain.model

/** Contacto de emergencia proveniente de GET /support/emergency-contacts. */
data class EmergencyContact(
    val name: String,
    val phone: String,
    val type: String,       // "EMERGENCY" | "POLICE" | "AMBULANCE" | "FIRE" | "TRANSIT" | "TOW_TRUCK" | "LEGAL"
    val description: String = ""
)

/** Taller cercano proveniente de GET /support/workshops. */
data class Workshop(
    val name: String,
    val address: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double? = null
)
