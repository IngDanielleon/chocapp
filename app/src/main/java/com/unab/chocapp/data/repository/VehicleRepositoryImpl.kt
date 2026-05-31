package com.unab.chocapp.data.repository

import android.content.Context
import android.net.Uri
import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.repository.VehicleRepository
import com.unab.chocapp.util.toMultipartPart
import com.unab.chocapp.util.toRequestBody

class VehicleRepositoryImpl(
    private val api: ChocAppApi,
    private val context: Context
) : VehicleRepository {

    override suspend fun getVehicles(): Resource<List<Vehicle>> =
        safeApiCall { api.getVehicles() }

    override suspend fun getVehicle(id: String): Resource<Vehicle> =
        safeApiCall { api.getVehicleById(id) }

    override suspend fun createVehicle(
        plate: String, brand: String, model: String,
        year: Int, color: String, type: String, photoUri: Uri?
    ): Resource<Vehicle> = safeApiCall {
        val fields = buildMap {
            put("plate", plate.toRequestBody())
            put("brand", brand.toRequestBody())
            put("model", model.toRequestBody())
            put("year",  year.toString().toRequestBody())
            put("color", color.toRequestBody())
            put("type",  type.toRequestBody())
        }
        val photoPart = photoUri?.toMultipartPart(context, "photo")
        api.createVehicle(fields, photoPart)
    }
}
