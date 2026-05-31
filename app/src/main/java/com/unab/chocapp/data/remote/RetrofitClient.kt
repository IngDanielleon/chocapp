package com.unab.chocapp.data.remote

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.unab.chocapp.BuildConfig
import com.unab.chocapp.data.remote.interceptor.AuthInterceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Fábrica singleton del cliente Retrofit configurado con AuthInterceptor y snake_case Gson. */
object RetrofitClient {

    /**
     * Crea la instancia de [ChocAppApi].
     * @param tokenProvider Lambda suspendida que devuelve el token Bearer guardado en DataStore.
     */
    fun create(tokenProvider: suspend () -> String?): ChocAppApi {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.ENABLE_LOGS)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenProvider))
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)   // Subida de fotos pesadas
            .build()

        // LOWER_CASE_WITH_UNDERSCORES convierte camelCase → snake_case automáticamente
        val gson = GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ChocAppApi::class.java)
    }
}
