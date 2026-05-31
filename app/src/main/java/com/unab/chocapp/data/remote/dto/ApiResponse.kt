package com.unab.chocapp.data.remote.dto

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import retrofit2.HttpException
import java.io.IOException

/** Envoltorio estándar de todas las respuestas de la API (excepto export-pdf). */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String = "",
    @SerializedName("data") val data: T? = null,
    val errors: Map<String, List<String>>? = null,
    val meta: PaginationMeta? = null
)

data class PaginationMeta(
    val currentPage: Int,
    val lastPage: Int,
    val perPage: Int,
    val total: Int
)

/** Resultado sellado para comunicar estados entre repositorios y ViewModels. */
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(
        val message: String,
        val errors: Map<String, List<String>>? = null,
        val code: Int = 0
    ) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}

/**
 * Ejecuta un bloque de llamada a la API y convierte el resultado en [Resource].
 * Maneja automáticamente errores HTTP, de red y de validación (422).
 */
suspend fun <T> safeApiCall(call: suspend () -> ApiResponse<T>): Resource<T> {
    return try {
        val response = call()
        if (response.success && response.data != null) {
            Resource.Success(response.data)
        } else {
            Resource.Error(
                message = response.message.ifBlank { "Error desconocido" },
                errors  = response.errors
            )
        }
    } catch (e: HttpException) {
        val body = e.response()?.errorBody()?.string()
        val parsed = runCatching {
            Gson().fromJson(body, ApiResponse::class.java)
        }.getOrNull()
        Resource.Error(
            message = parsed?.message ?: "Error del servidor (${e.code()})",
            code    = e.code()
        )
    } catch (e: IOException) {
        Resource.Error("Sin conexión a internet. Verifica tu red.")
    } catch (e: Exception) {
        Resource.Error("Error inesperado: ${e.localizedMessage}")
    }
}
