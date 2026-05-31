package com.unab.chocapp.data.repository

import android.content.Context
import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.request.CreateThirdPartyRequest
import com.unab.chocapp.data.remote.dto.request.UpdateIncidentRequest
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.IncidentDraft
import com.unab.chocapp.domain.model.ThirdParty
import com.unab.chocapp.domain.repository.IncidentRepository
import com.unab.chocapp.util.toMultipartPart
import com.unab.chocapp.util.toRequestBody
import okhttp3.MultipartBody
import okhttp3.ResponseBody

class IncidentRepositoryImpl(
    private val api: ChocAppApi,
    private val context: Context
) : IncidentRepository {

    override suspend fun getIncidents(status: String?, page: Int): Resource<List<Incident>> =
        safeApiCall { api.getIncidents(status = status, page = page) }

    override suspend fun getIncident(id: String): Resource<Incident> =
        safeApiCall { api.getIncidentById(id) }

    override suspend fun createIncident(draft: IncidentDraft): Resource<Incident> = safeApiCall {
        val fields = buildMap {
            put("vehicle_id",        draft.vehicleId.toRequestBody())
            put("description",       draft.description.toRequestBody())
            put("incident_date",     draft.incidentDate.toRequestBody())
            put("incident_time",     draft.incidentTime.toRequestBody())
            put("location_address",  draft.locationAddress.toRequestBody())
            put("latitude",          (draft.latitude ?: 0.0).toString().toRequestBody())
            put("longitude",         (draft.longitude ?: 0.0).toString().toRequestBody())
            put("weather_condition", draft.weatherCondition.name.toRequestBody())
            put("road_condition",    draft.roadCondition.name.toRequestBody())
            draft.title.takeIf { it.isNotBlank() }
                ?.let { put("title", it.toRequestBody()) }
            draft.policeReportNumber
                ?.let { put("police_report_number", it.toRequestBody()) }
        }

        // Construye photos[N][file] y photos[N][angle] para cada foto
        val photoParts: List<MultipartBody.Part> = draft.photoSelections
            .flatMapIndexed { index, selection ->
                listOf(
                    selection.uri.toMultipartPart(context, "photos[$index][file]"),
                    MultipartBody.Part.createFormData("photos[$index][angle]", selection.angle.name)
                )
            }

        api.createIncident(fields, photoParts)
    }

    override suspend fun updateIncident(id: String, request: UpdateIncidentRequest): Resource<Incident> =
        safeApiCall { api.updateIncident(id, request) }

    override suspend fun deleteIncident(id: String): Resource<Unit> =
        safeApiCall { api.deleteIncident(id) }

    override suspend fun exportPdf(id: String): Resource<ResponseBody> = try {
        val body = api.exportIncidentPdf(id)
        Resource.Success(body)
    } catch (e: Exception) {
        Resource.Error("No se pudo generar el PDF: ${e.localizedMessage}")
    }

    override suspend fun addThirdParty(
        incidentId: String, partyType: String, plate: String?,
        driverName: String?, driverPhone: String?,
        insuranceCompany: String?, insurancePolicy: String?
    ): Resource<ThirdParty> = safeApiCall {
        api.addThirdParty(
            incidentId,
            CreateThirdPartyRequest(
                partyType        = partyType,
                plate            = plate,
                driverName       = driverName,
                driverPhone      = driverPhone,
                insuranceCompany = insuranceCompany,
                insurancePolicy  = insurancePolicy
            )
        )
    }
}
