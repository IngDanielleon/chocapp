package com.unab.chocapp.domain.repository

import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.Vehicle

interface ChocRepository {
    suspend fun getVehicles(): Result<List<Vehicle>>
    suspend fun getVehicleById(id: String): Result<Vehicle>
    suspend fun getIncidents(): Result<List<Incident>>
    suspend fun getIncidentById(id: String): Result<Incident>
}
