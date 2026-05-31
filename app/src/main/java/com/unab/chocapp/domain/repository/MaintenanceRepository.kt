package com.unab.chocapp.domain.repository

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.request.CreateMaintenanceRequest
import com.unab.chocapp.domain.model.MaintenanceRecord

interface MaintenanceRepository {
    suspend fun getHistory(vehicleId: String): Resource<List<MaintenanceRecord>>
    suspend fun createRecord(vehicleId: String, request: CreateMaintenanceRequest): Resource<MaintenanceRecord>
    suspend fun updateRecord(vehicleId: String, recordId: String, request: CreateMaintenanceRequest): Resource<MaintenanceRecord>
    suspend fun deleteRecord(vehicleId: String, recordId: String): Resource<Unit>
}
