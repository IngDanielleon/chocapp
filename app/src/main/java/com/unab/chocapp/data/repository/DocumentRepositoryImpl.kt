package com.unab.chocapp.data.repository

import android.content.Context
import android.net.Uri
import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.Document
import com.unab.chocapp.domain.repository.DocumentRepository
import com.unab.chocapp.util.toMultipartPart
import com.unab.chocapp.util.toRequestBody

class DocumentRepositoryImpl(
    private val api: ChocAppApi,
    private val context: Context
) : DocumentRepository {

    override suspend fun getDocuments(vehicleId: String): Resource<List<Document>> =
        safeApiCall { api.getDocuments(vehicleId) }

    override suspend fun upsertDocument(
        vehicleId: String, type: String, documentNumber: String,
        issueDate: String?, expiryDate: String, pdfUri: Uri?
    ): Resource<Document> = safeApiCall {
        val fields = buildMap {
            put("type",            type.toRequestBody())
            put("document_number", documentNumber.toRequestBody())
            put("expiry_date",     expiryDate.toRequestBody())
            issueDate?.let { put("issue_date", it.toRequestBody()) }
        }
        val pdfPart = pdfUri?.toMultipartPart(context, "pdf_file")
        api.upsertDocument(vehicleId, fields, pdfPart)
    }

    override suspend fun deleteDocument(vehicleId: String, docId: String): Resource<Unit> =
        safeApiCall { api.deleteDocument(vehicleId, docId) }
}
