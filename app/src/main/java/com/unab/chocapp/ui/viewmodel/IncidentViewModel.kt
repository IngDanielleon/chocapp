package com.unab.chocapp.ui.viewmodel

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.*
import com.unab.chocapp.domain.usecase.incident.CreateIncidentUseCase
import com.unab.chocapp.domain.usecase.incident.GetIncidentsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody

data class IncidentUiState(
    val draft: IncidentDraft = IncidentDraft(),
    val incidents: List<Incident> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingPdf: Boolean = false,
    val error: String? = null,
    val submitSuccess: Boolean = false
)

sealed class IncidentEvent {
    data class OpenPdf(val uri: Uri) : IncidentEvent()
    data class ShowError(val message: String) : IncidentEvent()
    data object SubmitSuccess : IncidentEvent()
}

/** ViewModel del flujo de registro de incidentes y listado de incidentes propios. */
class IncidentViewModel(
    private val createIncidentUseCase: CreateIncidentUseCase,
    private val getIncidentsUseCase: GetIncidentsUseCase,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(IncidentUiState())
    val uiState: StateFlow<IncidentUiState> = _uiState.asStateFlow()

    val events = MutableSharedFlow<IncidentEvent>()

    init { loadIncidents() }

    // ─── Mutaciones del draft ────────────────────────────────

    fun selectVehicle(vehicleId: String) =
        _uiState.update { it.copy(draft = it.draft.copy(vehicleId = vehicleId)) }

    fun updateContext(
        description: String, incidentDate: String, incidentTime: String,
        weather: WeatherCondition, road: RoadCondition,
        locationAddress: String, latitude: Double?, longitude: Double?
    ) = _uiState.update {
        it.copy(draft = it.draft.copy(
            description      = description,
            incidentDate     = incidentDate,
            incidentTime     = incidentTime,
            weatherCondition = weather,
            roadCondition    = road,
            locationAddress  = locationAddress,
            latitude         = latitude,
            longitude        = longitude
        ))
    }

    fun addPhoto(uri: Uri, angle: PhotoAngle) {
        val current = _uiState.value.draft.photoSelections.toMutableList()
        current.removeAll { it.angle == angle }   // Reemplaza si el ángulo ya fue capturado
        current.add(PhotoSelection(uri, angle))
        _uiState.update { it.copy(draft = it.draft.copy(photoSelections = current)) }
    }

    fun removePhoto(angle: PhotoAngle) {
        val updated = _uiState.value.draft.photoSelections.filter { it.angle != angle }
        _uiState.update { it.copy(draft = it.draft.copy(photoSelections = updated)) }
    }

    /** Devuelve una Uri en MediaStore para que la cámara escriba la foto. */
    fun createCameraImageUri(): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "choc_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ChocApp")
            }
        }
        return context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
        ) ?: error("No se pudo crear la Uri de imagen")
    }

    // ─── Envío a la API ──────────────────────────────────────

    fun submitIncident() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = createIncidentUseCase(_uiState.value.draft)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, submitSuccess = true, draft = IncidentDraft()) }
                    events.emit(IncidentEvent.SubmitSuccess)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                    events.emit(IncidentEvent.ShowError(result.message))
                }
                is Resource.Loading -> Unit
            }
        }
    }

    // ─── Lista de incidentes ─────────────────────────────────

    fun loadIncidents(status: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val r = getIncidentsUseCase(status)) {
                is Resource.Success -> _uiState.update { it.copy(isLoading = false, incidents = r.data) }
                is Resource.Error   -> _uiState.update { it.copy(isLoading = false, error = r.message) }
                is Resource.Loading -> Unit
            }
        }
    }

    // ─── PDF ─────────────────────────────────────────────────

    fun exportPdf(incidentId: String, pdfBody: ResponseBody) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPdf = true) }
            try {
                val uri = savePdfToDownloads(pdfBody, "reporte_$incidentId.pdf")
                events.emit(IncidentEvent.OpenPdf(uri))
            } catch (e: Exception) {
                events.emit(IncidentEvent.ShowError("No se pudo guardar el PDF: ${e.localizedMessage}"))
            } finally {
                _uiState.update { it.copy(isLoadingPdf = false) }
            }
        }
    }

    private suspend fun savePdfToDownloads(body: ResponseBody, filename: String): Uri =
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, filename)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            }
            val uri = context.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI, values
            )!!
            context.contentResolver.openOutputStream(uri)!!.use { out ->
                body.byteStream().use { it.copyTo(out) }
            }
            uri
        }

    fun clearError() = _uiState.update { it.copy(error = null) }

    class Factory(
        private val createIncidentUseCase: CreateIncidentUseCase,
        private val getIncidentsUseCase: GetIncidentsUseCase,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            IncidentViewModel(createIncidentUseCase, getIncidentsUseCase, context) as T
    }
}
