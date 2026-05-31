package com.unab.chocapp.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.unab.chocapp.domain.model.IncidentReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class IncidentViewModel : ViewModel() {
    private val _report = MutableStateFlow(IncidentReport())
    val report: StateFlow<IncidentReport> = _report

    fun updateContext(title: String, description: String, weather: String, roadState: String) {
        _report.value = _report.value.copy(
            title = title,
            description = description,
            weather = weather,
            roadState = roadState
        )
    }

    fun updatePhotos(uris: List<Uri>) {
        _report.value = _report.value.copy(photoUris = uris)
    }

    fun submitReport() {
        // Logic to send to Retrofit API
    }
}
