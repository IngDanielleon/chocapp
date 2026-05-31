package com.unab.chocapp.data.remote.dto.request

data class UpsertDocumentFields(
    val type: String,           // "SOAT"|"TECNOMECANICA"|"LICENCIA"
    val documentNumber: String,
    val issueDate: String? = null,
    val expiryDate: String,
    val notes: String? = null
    // pdf_file se envía por separado como MultipartBody.Part
)
