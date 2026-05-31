package com.unab.chocapp.domain.repository

import android.net.Uri
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.Document

interface DocumentRepository {
    suspend fun getDocuments(vehicleId: String): Resource<List<Document>>
    suspend fun upsertDocument(
        vehicleId: String, type: String, documentNumber: String,
        issueDate: String?, expiryDate: String, pdfUri: Uri? = null
    ): Resource<Document>
    suspend fun deleteDocument(vehicleId: String, docId: String): Resource<Unit>
}
