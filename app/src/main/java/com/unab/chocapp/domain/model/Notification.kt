package com.unab.chocapp.domain.model

import java.util.Date

data class Notification(
    val id: String,
    val title: String,
    val description: String,
    val date: Date,
    val isRead: Boolean,
    val type: NotificationType
)

enum class NotificationType {
    ALERT,
    INFO,
    SUCCESS,
    DOCUMENT_EXPIRING
}
