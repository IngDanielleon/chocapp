package com.unab.chocapp.domain.model

/** Tercero involucrado en un incidente. */
data class ThirdParty(
    val id: String,
    val partyType: PartyType,
    val plate: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val color: String? = null,
    val driverName: String? = null,
    val driverId: String? = null,
    val driverPhone: String? = null,
    val insuranceCompany: String? = null,
    val insurancePolicy: String? = null
)

enum class PartyType { VEHICULO, PEATON, CICLISTA }
