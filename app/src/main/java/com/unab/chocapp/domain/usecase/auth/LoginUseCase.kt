package com.unab.chocapp.domain.usecase.auth

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.AuthData
import com.unab.chocapp.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Resource<AuthData> {
        if (email.isBlank()) return Resource.Error("El correo es requerido.")
        if (password.length < 8) return Resource.Error("La contraseña debe tener mínimo 8 caracteres.")
        return authRepository.login(email.trim(), password)
    }
}
