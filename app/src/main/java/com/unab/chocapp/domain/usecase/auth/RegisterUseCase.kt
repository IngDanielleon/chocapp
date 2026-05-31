package com.unab.chocapp.domain.usecase.auth

import android.net.Uri
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.AuthData
import com.unab.chocapp.domain.repository.AuthRepository

class RegisterUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        idType: String,
        idNumber: String,
        phoneNumber: String,
        profilePicUri: Uri? = null
    ): Resource<AuthData> {
        if (name.isBlank())     return Resource.Error("El nombre es requerido.")
        if (email.isBlank())    return Resource.Error("El correo es requerido.")
        if (password.length < 8) return Resource.Error("La contraseña debe tener mínimo 8 caracteres.")
        if (idNumber.isBlank()) return Resource.Error("El número de identificación es requerido.")
        if (phoneNumber.isBlank()) return Resource.Error("El teléfono es requerido.")
        return authRepository.register(name.trim(), email.trim(), password, idType, idNumber.trim(), phoneNumber.trim(), true, profilePicUri)
    }
}
