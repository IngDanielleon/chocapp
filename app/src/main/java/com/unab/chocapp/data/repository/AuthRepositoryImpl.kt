package com.unab.chocapp.data.repository

import android.content.Context
import android.net.Uri
import com.unab.chocapp.data.local.TokenStore
import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.data.remote.dto.request.ForgotPasswordRequest
import com.unab.chocapp.data.remote.dto.request.LoginRequest
import com.unab.chocapp.data.remote.dto.safeApiCall
import com.unab.chocapp.domain.model.AuthData
import com.unab.chocapp.domain.model.User
import com.unab.chocapp.domain.repository.AuthRepository
import com.unab.chocapp.util.toMultipartPart
import com.unab.chocapp.util.toRequestBody

class AuthRepositoryImpl(
    private val api: ChocAppApi,
    private val tokenStore: TokenStore,
    private val context: Context
) : AuthRepository {

    override suspend fun register(
        name: String, email: String, password: String,
        idType: String, idNumber: String, phoneNumber: String,
        termsAccepted: Boolean, profilePicUri: Uri?
    ): Resource<AuthData> {
        val result = safeApiCall {
            val fields = buildMap {
                put("name",                  name.toRequestBody())
                put("email",                 email.toRequestBody())
                put("password",              password.toRequestBody())
                put("password_confirmation", password.toRequestBody())
                put("id_type",               idType.toRequestBody())
                put("id_number",             idNumber.toRequestBody())
                put("phone_number",          phoneNumber.toRequestBody())
                put("terms_accepted",        (if (termsAccepted) "1" else "0").toRequestBody())
            }
            val picPart = profilePicUri?.toMultipartPart(context, "profile_pic")
            api.register(fields, picPart)
        }
        if (result is Resource.Success) {
            tokenStore.save(result.data.token)
            tokenStore.saveUserId(result.data.user.id)
        }
        return result
    }

    override suspend fun login(email: String, password: String): Resource<AuthData> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is Resource.Success) {
            tokenStore.save(result.data.token)
            tokenStore.saveUserId(result.data.user.id)
        }
        return result
    }

    override suspend fun logout(): Resource<Unit> {
        val result = safeApiCall { api.logout() }
        tokenStore.clear()
        return result
    }

    override suspend fun getProfile(): Resource<User> =
        safeApiCall { api.getProfile() }

    override suspend fun updateFcmToken(token: String): Resource<User> = safeApiCall {
        val fields = mapOf("fcm_token" to token.toRequestBody())
        api.updateProfile(fields, null)
    }

    override suspend fun forgotPassword(email: String): Resource<Unit> =
        safeApiCall { api.forgotPassword(ForgotPasswordRequest(email)) }

    override suspend fun isLoggedIn(): Boolean =
        tokenStore.getToken() != null
}
