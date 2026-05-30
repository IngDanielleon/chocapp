package com.unab.chocapp.domain.model

data class Vehicle(
    val id: String,
    val plate: String,
    val brand: String,
    val model: String,
    val year: Int,
    val color: String,
    val insuranceStatus: InsuranceStatus
)

enum class InsuranceStatus {
    VIGENTE,
    VENCE_PRONTO,
    VENCIDO
}
