package com.unab.chocapp.data.repository

import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.repository.ChocRepository

class ChocRepositoryImpl(
    private val api: ChocAppApi
) : ChocRepository {

    override suspend fun getVehicles(): Result<List<Vehicle>> {
        return try {
            val response = api.getVehicles()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVehicleById(id: String): Result<Vehicle> {
        return try {
            val response = api.getVehicleById(id)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getIncidents(): Result<List<Incident>> {
        return try {
            val response = api.getIncidents()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getIncidentById(id: String): Result<Incident> {
        return try {
            val response = api.getIncidentById(id)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
