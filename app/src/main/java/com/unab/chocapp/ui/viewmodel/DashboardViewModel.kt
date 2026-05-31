package com.unab.chocapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.Incident
import com.unab.chocapp.domain.model.Vehicle
import com.unab.chocapp.domain.usecase.GetVehiclesUseCase
import com.unab.chocapp.domain.usecase.incident.GetIncidentsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val vehicles: List<Vehicle> = emptyList(),
    val recentIncidents: List<Incident> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/** ViewModel del Dashboard: carga vehículos e incidentes recientes en paralelo. */
class DashboardViewModel(
    private val getVehiclesUseCase: GetVehiclesUseCase,
    private val getIncidentsUseCase: GetIncidentsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init { loadAll() }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val vehiclesResult  = getVehiclesUseCase()
            val incidentsResult = getIncidentsUseCase()
            _uiState.update { state ->
                state.copy(
                    isLoading       = false,
                    vehicles        = if (vehiclesResult  is Resource.Success) vehiclesResult.data  else state.vehicles,
                    recentIncidents = if (incidentsResult is Resource.Success) incidentsResult.data.take(3) else state.recentIncidents,
                    error           = (vehiclesResult as? Resource.Error)?.message
                        ?: (incidentsResult as? Resource.Error)?.message
                )
            }
        }
    }

    class Factory(
        private val getVehiclesUseCase: GetVehiclesUseCase,
        private val getIncidentsUseCase: GetIncidentsUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(getVehiclesUseCase, getIncidentsUseCase) as T
    }
}
