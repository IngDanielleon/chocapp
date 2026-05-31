package com.unab.chocapp.domain.model

/** Notificación del usuario. Los tipos deben coincidir exactamente con los valores de la API. */
data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val isRead: Boolean,
    val readAt: String? = null,
    val createdAt: String
)

/** Tipos exactos de la API (SUCCESS no existe, INCIDENT_UPDATE y MAINTENANCE_REMINDER son nuevos). */
enum class NotificationType {
    INCIDENT_UPDATE,
    DOCUMENT_EXPIRING,
    MAINTENANCE_REMINDER,
    ALERT,
    INFO
}
