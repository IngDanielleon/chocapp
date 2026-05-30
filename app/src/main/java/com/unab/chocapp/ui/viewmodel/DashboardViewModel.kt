package com.unab.chocapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.usecase.GetVehiclesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val getVehiclesUseCase: GetVehiclesUseCase
) : ViewModel() {

    private val _vehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadVehicles()
    }

    fun loadVehicles() {
        viewModelScope.launch {
            _isLoading.value = true
            getVehiclesUseCase().onSuccess {
                _vehicles.value = it
            }.onFailure {
                // Handle error
            }
            _isLoading.value = false
        }
    }
}
