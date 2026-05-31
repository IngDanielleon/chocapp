package com.unab.chocapp.domain.usecase.incident

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.IncidentDraft
import com.unab.chocapp.domain.repository.IncidentRepository

/** Valida el borrador antes de enviarlo a la API. Requiere mínimo 4 fotos. */
class CreateIncidentUseCase(private val incidentRepository: IncidentRepository) {
    suspend operator fun invoke(draft: IncidentDraft): Resource<Incident> {
        if (draft.vehicleId.isBlank())      return Resource.Error("Selecciona un vehículo.")
        if (draft.description.length < 10)  return Resource.Error("La descripción debe tener mínimo 10 caracteres.")
        if (draft.photoSelections.size < 4) return Resource.Error("Se requieren mínimo 4 fotografías del vehículo.")
        if (draft.incidentDate.isBlank())   return Resource.Error("Selecciona la fecha del incidente.")
        if (draft.incidentTime.isBlank())   return Resource.Error("Selecciona la hora del incidente.")
        return incidentRepository.createIncident(draft)
    }
}
