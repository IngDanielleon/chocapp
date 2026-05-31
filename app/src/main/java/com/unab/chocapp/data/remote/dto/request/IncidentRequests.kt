package com.unab.chocapp.data.remote.dto.request

data class UpdateIncidentRequest(
    val title: String? = null,
    val description: String? = null,
    val status: String? = null,            // "BORRADOR"|"REPORTADO"|"EN_REVISION"|"FINALIZADO"
    val policeReportNumber: String? = null
)

data class CreateThirdPartyRequest(
    val partyType: String,                 // "VEHICULO"|"PEATON"|"CICLISTA"
    val plate: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val color: String? = null,
    val driverName: String? = null,        // snake_case automático via Gson
    val driverId: String? = null,
    val driverPhone: String? = null,
    val insuranceCompany: String? = null,
    val insurancePolicy: String? = null
)
