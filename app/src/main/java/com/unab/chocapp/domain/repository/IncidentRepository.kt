package com.unab.chocapp.domain.repository

import android.net.Uri
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.request.UpdateIncidentRequest
import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.IncidentDraft
import com.unab.chocapp.domain.model.ThirdParty
import okhttp3.ResponseBody

interface IncidentRepository {
    suspend fun getIncidents(status: String? = null, page: Int = 1): Resource<List<Incident>>
    suspend fun getIncident(id: String): Resource<Incident>
    suspend fun createIncident(draft: IncidentDraft): Resource<Incident>
    suspend fun updateIncident(id: String, request: UpdateIncidentRequest): Resource<Incident>
    suspend fun deleteIncident(id: String): Resource<Unit>
    suspend fun exportPdf(id: String): Resource<ResponseBody>
    suspend fun addThirdParty(incidentId: String, partyType: String, plate: String?, driverName: String?, driverPhone: String?, insuranceCompany: String?, insurancePolicy: String?): Resource<ThirdParty>
}
