package com.unab.chocapp.domain.repository

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.AppNotification

interface NotificationRepository {
    suspend fun getNotifications(unreadOnly: Boolean = false, page: Int = 1): Resource<List<AppNotification>>
    suspend fun markAsRead(id: String): Resource<Unit>
    suspend fun markAllAsRead(): Resource<Unit>
    suspend fun delete(id: String): Resource<Unit>
}
