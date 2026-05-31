package com.unab.chocapp.domain.repository

import android.net.Uri
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.Vehicle

interface VehicleRepository {
    suspend fun getVehicles(): Resource<List<Vehicle>>
    suspend fun getVehicle(id: String): Resource<Vehicle>
    suspend fun createVehicle(
        plate: String, brand: String, model: String,
        year: Int, color: String, type: String,
        photoUri: Uri? = null
    ): Resource<Vehicle>
}
