package com.unab.chocapp.domain.model

import android.net.Uri

/**
 * Incidente registrado. Los valores del enum `IncidentStatus` son exactamente los de la API:
 * BORRADOR, REPORTADO, EN_REVISION, FINALIZADO (no PENDING/IN_PROGRESS/RESOLVED).
 */
data class Incident(
    val id: String,
    val vehicleId: String,
    val title: String,
    val description: String,
    val incidentDate: String,           // "YYYY-MM-DD"
    val incidentTime: String,           // "HH:mm"
    val locationAddress: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val weatherCondition: WeatherCondition = WeatherCondition.SOLEADO,
    val roadCondition: RoadCondition = RoadCondition.BUEN_ESTADO,
    val policeReportNumber: String? = null,
    val status: IncidentStatus,
    val coverPhotoUrl: String? = null,
    val photos: List<IncidentPhoto> = emptyList(),
    val thirdParties: List<ThirdParty> = emptyList(),
    val reportPdfUrl: String? = null,
    val vehicle: Vehicle? = null
)

enum class IncidentStatus { BORRADOR, REPORTADO, EN_REVISION, FINALIZADO }
enum class WeatherCondition { SOLEADO, LLUVIOSO, NUBLADO, NOCHE }
enum class RoadCondition    { BUEN_ESTADO, HUMEDO, HUECOS, DERRUMBE }

/**
 * Borrador en memoria del incidente que se está registrando.
 * Reemplaza a IncidentReport con todos los campos requeridos por la API.
 */
data class IncidentDraft(
    val vehicleId: String = "",
    val title: String = "",
    val description: String = "",
    val incidentDate: String = "",      // "YYYY-MM-DD"
    val incidentTime: String = "",      // "HH:mm"
    val locationAddress: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val weatherCondition: WeatherCondition = WeatherCondition.SOLEADO,
    val roadCondition: RoadCondition = RoadCondition.BUEN_ESTADO,
    val policeReportNumber: String? = null,
    val photoSelections: List<PhotoSelection> = emptyList()
)
