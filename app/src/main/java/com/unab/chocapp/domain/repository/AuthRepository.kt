package com.unab.chocapp.domain.repository

import android.net.Uri
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.AuthData
import com.unab.chocapp.domain.model.User

interface AuthRepository {
    suspend fun register(
        name: String,
        email: String,
        password: String,
        idType: String,
        idNumber: String,
        phoneNumber: String,
        termsAccepted: Boolean = true,
        profilePicUri: Uri? = null
    ): Resource<AuthData>

    suspend fun login(email: String, password: String): Resource<AuthData>
    suspend fun logout(): Resource<Unit>
    suspend fun getProfile(): Resource<User>
    suspend fun updateFcmToken(token: String): Resource<User>
    suspend fun forgotPassword(email: String): Resource<Unit>
    suspend fun isLoggedIn(): Boolean
}
