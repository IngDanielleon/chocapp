package com.unab.chocapp.domain.usecase.auth

import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Resource<Unit> = authRepository.logout()
}
