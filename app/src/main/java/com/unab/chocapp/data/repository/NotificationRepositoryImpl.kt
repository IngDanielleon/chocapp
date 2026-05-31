package com.unab.chocapp.data.repository

import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.AppNotification
import com.unab.chocapp.domain.repository.NotificationRepository

class NotificationRepositoryImpl(
    private val api: ChocAppApi
) : NotificationRepository {

    override suspend fun getNotifications(unreadOnly: Boolean, page: Int): Resource<List<AppNotification>> =
        safeApiCall { api.getNotifications(unreadOnly = unreadOnly, page = page) }

    override suspend fun markAsRead(id: String): Resource<Unit> =
        safeApiCall { api.markAsRead(id) }

    override suspend fun markAllAsRead(): Resource<Unit> =
        safeApiCall { api.markAllAsRead() }

    override suspend fun delete(id: String): Resource<Unit> =
        safeApiCall { api.deleteNotification(id) }
}
