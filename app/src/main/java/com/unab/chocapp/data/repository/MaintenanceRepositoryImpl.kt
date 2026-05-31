package com.unab.chocapp.data.repository

import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.request.CreateMaintenanceRequest
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.MaintenanceRecord
import com.unab.chocapp.domain.repository.MaintenanceRepository

class MaintenanceRepositoryImpl(
    private val api: ChocAppApi
) : MaintenanceRepository {

    override suspend fun getHistory(vehicleId: String): Resource<List<MaintenanceRecord>> =
        safeApiCall { api.getMaintenanceHistory(vehicleId) }

    override suspend fun createRecord(vehicleId: String, request: CreateMaintenanceRequest): Resource<MaintenanceRecord> =
        safeApiCall { api.createMaintenanceRecord(vehicleId, request) }

    override suspend fun updateRecord(vehicleId: String, recordId: String, request: CreateMaintenanceRequest): Resource<MaintenanceRecord> =
        safeApiCall { api.updateMaintenanceRecord(vehicleId, recordId, request) }

    override suspend fun deleteRecord(vehicleId: String, recordId: String): Resource<Unit> =
        safeApiCall { api.deleteMaintenanceRecord(vehicleId, recordId) }
}
