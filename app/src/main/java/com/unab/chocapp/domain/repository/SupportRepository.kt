package com.unab.chocapp.domain.repository

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.EmergencyContact
import com.unab.chocapp.domain.model.Workshop

interface SupportRepository {
    suspend fun getEmergencyContacts(): Resource<List<EmergencyContact>>
    suspend fun getNearbyWorkshops(latitude: Double, longitude: Double): Resource<List<Workshop>>
}
