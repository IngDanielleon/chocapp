package com.unab.chocapp.domain.usecase.incident

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.repository.IncidentRepository

class GetIncidentsUseCase(private val incidentRepository: IncidentRepository) {
    suspend operator fun invoke(status: String? = null, page: Int = 1): Resource<List<Incident>> =
        incidentRepository.getIncidents(status, page)
}
