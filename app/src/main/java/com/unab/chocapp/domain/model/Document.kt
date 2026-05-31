package com.unab.chocapp.domain.model

/** Documento vehicular (SOAT, Tecnomecánica, Licencia). `status` es un accessor calculado por la API. */
data class Document(
    val id: String,
    val vehicleId: String = "",
    val type: DocumentType,
    val documentNumber: String,
    val issueDate: String? = null,   // "YYYY-MM-DD"
    val expiryDate: String,          // "YYYY-MM-DD"
    val status: DocumentStatus,
    val daysRemaining: Int = 0,
    val pdfUrl: String? = null,
    val notes: String? = null
)

enum class DocumentType   { SOAT, TECNOMECANICA, LICENCIA }

/** Calculado por la API a partir de expiryDate. */
enum class DocumentStatus { VIGENTE, VENCE_PRONTO, VENCIDO }
