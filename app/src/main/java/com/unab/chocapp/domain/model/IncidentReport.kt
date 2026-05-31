package com.unab.chocapp.domain.model

import android.net.Uri

data class IncidentReport(
    var title: String = "",
    var description: String = "",
    var weather: String = "",
    var roadState: String = "",
    var location: String = "Calle 100 #15-30, Bogotá",
    var photoUris: List<Uri> = emptyList()
)
