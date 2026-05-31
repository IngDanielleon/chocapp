package com.unab.chocapp.data.repository

import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.EmergencyContact
import com.unab.chocapp.domain.model.Workshop
import com.unab.chocapp.domain.repository.SupportRepository

class SupportRepositoryImpl(
    private val api: ChocAppApi
) : SupportRepository {

    override suspend fun getEmergencyContacts(): Resource<List<EmergencyContact>> =
        safeApiCall { api.getEmergencyContacts() }

    override suspend fun getNearbyWorkshops(latitude: Double, longitude: Double): Resource<List<Workshop>> =
        safeApiCall { api.getNearbyWorkshops(latitude, longitude) }
}
