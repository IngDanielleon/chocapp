package com.unab.chocapp.data.remote

import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.Vehicle
import retrofit2.http.GET
import retrofit2.http.Path

interface ChocAppApi {
    @GET("vehicles")
    suspend fun getVehicles(): List<Vehicle>

    @GET("vehicles/{id}")
    suspend fun getVehicleById(@Path("id") id: String): Vehicle

    @GET("incidents")
    suspend fun getIncidents(): List<Incident>

    @GET("incidents/{id}")
    suspend fun getIncidentById(@Path("id") id: String): Incident

    companion object {
        const val BASE_URL = "https://api.chocapp.com/" // Placeholder URL
    }
}
