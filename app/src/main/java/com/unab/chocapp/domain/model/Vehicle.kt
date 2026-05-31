package com.unab.chocapp.domain.model

/** Vehículo registrado. `type` distingue automóvil de motocicleta (requerido por la API). */
data class Vehicle(
    val id: String,
    val userId: String = "",
    val plate: String,
    val brand: String,
    val model: String,
    val year: Int,
    val color: String,
    val type: VehicleType = VehicleType.AUTOMOVIL,
    val photoUrl: String? = null,
    val documents: List<Document> = emptyList()
)

enum class VehicleType { MOTOCICLETA, AUTOMOVIL }

/** Estado de seguro derivado del documento SOAT más reciente del vehículo. */
val Vehicle.insuranceStatus: DocumentStatus
    get() = documents
        .firstOrNull { it.type == DocumentType.SOAT }
        ?.status ?: DocumentStatus.VENCIDO
