package com.unab.chocapp.domain.model

/** Usuario autenticado. La API usa un solo campo `name`, no firstName+lastName. */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phoneNumber: String,
    val idType: IdType,
    val idNumber: String,
    val profilePicUrl: String? = null,
    val termsAccepted: Boolean = false
)

enum class IdType { CC, CE, PPT, PASAPORTE }

/** Datos devueltos por /auth/login y /auth/register. */
data class AuthData(
    val user: User,
    val token: String
)
