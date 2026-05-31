package com.unab.chocapp.domain.model

import android.net.Uri

/** Foto de un incidente con su ángulo. */
data class IncidentPhoto(
    val id: String,
    val angle: PhotoAngle,
    val imageUrl: String,
    val takenAt: String? = null
)

/** Ángulos exactos aceptados por la API. */
enum class PhotoAngle {
    FRONT, FRONT_RIGHT, RIGHT, REAR_RIGHT,
    REAR, REAR_LEFT, LEFT, FRONT_LEFT,
    INTERIOR, ODOMETER, EXTRA
}

/** Par (uri local, ángulo) para el flujo de captura antes de subir a la API. */
data class PhotoSelection(
    val uri: Uri,
    val angle: PhotoAngle
)

/** Configuración de un hotspot sobre la ilustración del auto. */
data class PhotoHotspot(
    val angle: PhotoAngle,
    val labelEs: String,
    val isRequired: Boolean = true
)

val PHOTO_HOTSPOTS = listOf(
    PhotoHotspot(PhotoAngle.FRONT,       "Frente",       isRequired = true),
    PhotoHotspot(PhotoAngle.FRONT_LEFT,  "Frontal Izq",  isRequired = true),
    PhotoHotspot(PhotoAngle.FRONT_RIGHT, "Frontal Der",  isRequired = true),
    PhotoHotspot(PhotoAngle.LEFT,        "Lateral Izq",  isRequired = false),
    PhotoHotspot(PhotoAngle.RIGHT,       "Lateral Der",  isRequired = false),
    PhotoHotspot(PhotoAngle.REAR_LEFT,   "Trasero Izq",  isRequired = false),
    PhotoHotspot(PhotoAngle.REAR_RIGHT,  "Trasero Der",  isRequired = false),
    PhotoHotspot(PhotoAngle.REAR,        "Trasero",      isRequired = true),
    PhotoHotspot(PhotoAngle.INTERIOR,    "Interior",     isRequired = false),
    PhotoHotspot(PhotoAngle.ODOMETER,    "Odómetro",     isRequired = false),
    PhotoHotspot(PhotoAngle.EXTRA,       "Extra",        isRequired = false)
)
