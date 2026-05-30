package com.unab.chocapp.domain.model

import java.util.Date

data class Incident(
    val id: String,
    val vehicleId: String,
    val title: String,
    val description: String,
    val date: Date,
    val location: String,
    val status: IncidentStatus,
    val imageUrls: List<String>
)

enum class IncidentStatus {
    PENDING,
    IN_PROGRESS,
    RESOLVED,
    CANCELLED
}
