package com.unab.chocapp.data.remote

import com.unab.chocapp.data.remote.dto.ApiResponse
import com.unab.chocapp.data.remote.dto.request.*
import com.unab.chocapp.domain.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.*

/** Interfaz Retrofit con los 35 endpoints de la API ChocApp. */
interface ChocAppApi {

    // ════════════════════════════════════════════════════════
    // AUTH
    // ════════════════════════════════════════════════════════

    @Multipart
    @POST("auth/register")
    suspend fun register(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profilePic: MultipartBody.Part? = null
    ): ApiResponse<AuthData>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthData>

    @POST("auth/social")
    suspend fun socialLogin(@Body body: SocialLoginRequest): ApiResponse<AuthData>

    @POST("auth/logout")
    suspend fun logout(): ApiResponse<Unit>

    @GET("auth/me")
    suspend fun getProfile(): ApiResponse<User>

    @Multipart
    @PUT("auth/profile")
    suspend fun updateProfile(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profilePic: MultipartBody.Part? = null
    ): ApiResponse<User>

    @POST("auth/password/forgot")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): ApiResponse<Unit>

    @POST("auth/password/reset")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): ApiResponse<Unit>

    // ════════════════════════════════════════════════════════
    // VEHÍCULOS
    // ════════════════════════════════════════════════════════

    @GET("vehicles")
    suspend fun getVehicles(): ApiResponse<List<Vehicle>>

    @Multipart
    @POST("vehicles")
    suspend fun createVehicle(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part? = null
    ): ApiResponse<Vehicle>

    @GET("vehicles/{id}")
    suspend fun getVehicleById(@Path("id") id: String): ApiResponse<Vehicle>

    @Multipart
    @PUT("vehicles/{id}")
    suspend fun updateVehicle(
        @Path("id") id: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part? = null
    ): ApiResponse<Vehicle>

    @DELETE("vehicles/{id}")
    suspend fun deleteVehicle(@Path("id") id: String): ApiResponse<Unit>

    // ════════════════════════════════════════════════════════
    // DOCUMENTOS
    // ════════════════════════════════════════════════════════

    @GET("vehicles/{vehicleId}/documents")
    suspend fun getDocuments(
        @Path("vehicleId") vehicleId: String
    ): ApiResponse<List<Document>>

    @Multipart
    @POST("vehicles/{vehicleId}/documents")
    suspend fun upsertDocument(
        @Path("vehicleId") vehicleId: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part pdfFile: MultipartBody.Part? = null
    ): ApiResponse<Document>

    @DELETE("vehicles/{vehicleId}/documents/{docId}")
    suspend fun deleteDocument(
        @Path("vehicleId") vehicleId: String,
        @Path("docId") docId: String
    ): ApiResponse<Unit>

    // ════════════════════════════════════════════════════════
    // INCIDENTES
    // ════════════════════════════════════════════════════════

    @GET("incidents")
    suspend fun getIncidents(
        @Query("status") status: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 15
    ): ApiResponse<List<Incident>>

    /** Crea un incidente con mínimo 4 fotos. Las partes de fotos van como photos[N][file] y photos[N][angle]. */
    @Multipart
    @POST("incidents")
    suspend fun createIncident(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photos: List<MultipartBody.Part>
    ): ApiResponse<Incident>

    @GET("incidents/{id}")
    suspend fun getIncidentById(@Path("id") id: String): ApiResponse<Incident>

    @PUT("incidents/{id}")
    suspend fun updateIncident(
        @Path("id") id: String,
        @Body body: UpdateIncidentRequest
    ): ApiResponse<Incident>

    @DELETE("incidents/{id}")
    suspend fun deleteIncident(@Path("id") id: String): ApiResponse<Unit>

    /** Retorna el PDF como stream binario — NO envuelto en ApiResponse. */
    @Streaming
    @GET("incidents/{id}/export-pdf")
    suspend fun exportIncidentPdf(@Path("id") id: String): ResponseBody

    @Multipart
    @POST("incidents/{id}/photos")
    suspend fun addPhotos(
        @Path("id") id: String,
        @Part photos: List<MultipartBody.Part>
    ): ApiResponse<Unit>

    @DELETE("incidents/{id}/photos/{photoId}")
    suspend fun deletePhoto(
        @Path("id") id: String,
        @Path("photoId") photoId: String
    ): ApiResponse<Unit>

    @POST("incidents/{id}/third-parties")
    suspend fun addThirdParty(
        @Path("id") id: String,
        @Body body: CreateThirdPartyRequest
    ): ApiResponse<ThirdParty>

    // ════════════════════════════════════════════════════════
    // MANTENIMIENTO
    // ════════════════════════════════════════════════════════

    @GET("vehicles/{vehicleId}/maintenance")
    suspend fun getMaintenanceHistory(
        @Path("vehicleId") vehicleId: String
    ): ApiResponse<List<MaintenanceRecord>>

    @POST("vehicles/{vehicleId}/maintenance")
    suspend fun createMaintenanceRecord(
        @Path("vehicleId") vehicleId: String,
        @Body body: CreateMaintenanceRequest
    ): ApiResponse<MaintenanceRecord>

    @PUT("vehicles/{vehicleId}/maintenance/{recordId}")
    suspend fun updateMaintenanceRecord(
        @Path("vehicleId") vehicleId: String,
        @Path("recordId") recordId: String,
        @Body body: CreateMaintenanceRequest
    ): ApiResponse<MaintenanceRecord>

    @DELETE("vehicles/{vehicleId}/maintenance/{recordId}")
    suspend fun deleteMaintenanceRecord(
        @Path("vehicleId") vehicleId: String,
        @Path("recordId") recordId: String
    ): ApiResponse<Unit>

    // ════════════════════════════════════════════════════════
    // NOTIFICACIONES
    // ════════════════════════════════════════════════════════

    @GET("notifications")
    suspend fun getNotifications(
        @Query("unread_only") unreadOnly: Boolean = false,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): ApiResponse<List<AppNotification>>

    @PATCH("notifications/read-all")
    suspend fun markAllAsRead(): ApiResponse<Unit>

    @PATCH("notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: String): ApiResponse<Unit>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: String): ApiResponse<Unit>

    // ════════════════════════════════════════════════════════
    // SOPORTE
    // ════════════════════════════════════════════════════════

    @GET("support/emergency-contacts")
    suspend fun getEmergencyContacts(): ApiResponse<List<EmergencyContact>>

    @GET("support/workshops")
    suspend fun getNearbyWorkshops(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius_km") radiusKm: Int = 10
    ): ApiResponse<List<Workshop>>

    companion object {
        const val BASE_URL = "https://chocapp.reddantechnology.com/api/v1/"
    }
}
