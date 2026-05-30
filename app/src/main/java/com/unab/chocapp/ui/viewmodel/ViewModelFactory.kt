package com.unab.chocapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.unab.chocapp.domain.usecase.GetVehiclesUseCase

class ViewModelFactory(
    private val getVehiclesUseCase: GetVehiclesUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(getVehiclesUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
