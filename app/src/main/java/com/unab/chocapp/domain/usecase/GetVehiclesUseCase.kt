package com.unab.chocapp.domain.usecase

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.repository.VehicleRepository

class GetVehiclesUseCase(private val vehicleRepository: VehicleRepository) {
    suspend operator fun invoke(): Resource<List<Vehicle>> =
        vehicleRepository.getVehicles()
}
