package com.unab.chocapp.di

import android.content.Context
import com.unab.chocapp.data.local.TokenStore
import com.unab.chocapp.data.local.TokenStoreImpl
import com.unab.chocapp.data.remote.ChocAppApi
import com.unab.chocapp.data.remote.RetrofitClient
import com.unab.chocapp.data.repository.*
import com.unab.chocapp.domain.repository.*
import com.unab.chocapp.domain.usecase.GetVehiclesUseCase
import com.unab.chocapp.domain.usecase.auth.LoginUseCase
import com.unab.chocapp.domain.usecase.auth.LogoutUseCase
import com.unab.chocapp.domain.usecase.auth.RegisterUseCase
import com.unab.chocapp.domain.usecase.incident.CreateIncidentUseCase
import com.unab.chocapp.domain.usecase.incident.GetIncidentsUseCase

/**
 * Módulo de inyección de dependencias manual (sin Hilt).
 * Se inicializa una sola vez en [com.unab.chocapp.ChocApp] y se accede vía `AppModule.instance`.
 */
class AppModule(context: Context) {

    // ─── Persistencia ───────────────────────────────────────
    val tokenStore: TokenStore = TokenStoreImpl(context.applicationContext)

    // ─── Red ────────────────────────────────────────────────
    val api: ChocAppApi = RetrofitClient.create { tokenStore.getToken() }

    // ─── Repositorios ───────────────────────────────────────
    val authRepository: AuthRepository =
        AuthRepositoryImpl(api, tokenStore, context.applicationContext)

    val vehicleRepository: VehicleRepository =
        VehicleRepositoryImpl(api, context.applicationContext)

    val incidentRepository: IncidentRepository =
        IncidentRepositoryImpl(api, context.applicationContext)

    val documentRepository: DocumentRepository =
        DocumentRepositoryImpl(api, context.applicationContext)

    val maintenanceRepository: MaintenanceRepository =
        MaintenanceRepositoryImpl(api)

    val notificationRepository: NotificationRepository =
        NotificationRepositoryImpl(api)

    val supportRepository: SupportRepository =
        SupportRepositoryImpl(api)

    // ─── Use Cases ──────────────────────────────────────────
    val loginUseCase         = LoginUseCase(authRepository)
    val registerUseCase      = RegisterUseCase(authRepository)
    val logoutUseCase        = LogoutUseCase(authRepository)
    val getVehiclesUseCase   = GetVehiclesUseCase(vehicleRepository)
    val getIncidentsUseCase  = GetIncidentsUseCase(incidentRepository)
    val createIncidentUseCase = CreateIncidentUseCase(incidentRepository)

    companion object {
        @Volatile private var _instance: AppModule? = null

        fun init(context: Context) {
            if (_instance == null) {
                synchronized(this) {
                    if (_instance == null) {
                        _instance = AppModule(context)
                    }
                }
            }
        }

        val instance: AppModule
            get() = _instance ?: error("AppModule no inicializado. Llama a AppModule.init(context) en Application.onCreate()")
    }
}
