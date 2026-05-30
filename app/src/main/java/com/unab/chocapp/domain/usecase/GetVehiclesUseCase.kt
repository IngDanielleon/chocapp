package com.unab.chocapp.domain.usecase

import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.repository.ChocRepository

class GetVehiclesUseCase(
    private val repository: ChocRepository
) {
    suspend operator fun invoke(): Result<List<Vehicle>> {
        return repository.getVehicles()
    }
}
