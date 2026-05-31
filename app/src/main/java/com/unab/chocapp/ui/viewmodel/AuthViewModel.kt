package com.unab.chocapp.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.unab.chocapp.data.remote.dto.Resource
import com.unab.chocapp.domain.model.User
import com.unab.chocapp.domain.usecase.auth.LoginUseCase
import com.unab.chocapp.domain.usecase.auth.LogoutUseCase
import com.unab.chocapp.domain.usecase.auth.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val successMessage: String? = null
)

/** ViewModel para login, registro y logout. Expone [AuthUiState] vía StateFlow. */
class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, fieldErrors = emptyMap()) }
            when (val result = loginUseCase(email, password)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, user = result.data.user, isLoggedIn = true)
                }
                is Resource.Error -> _uiState.update {
                    val fieldErrors = result.errors?.mapValues { e -> e.value.firstOrNull() ?: "" } ?: emptyMap()
                    it.copy(isLoading = false, error = result.message, fieldErrors = fieldErrors)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun register(
        name: String, email: String, password: String,
        idType: String, idNumber: String, phoneNumber: String,
        profilePicUri: Uri? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, fieldErrors = emptyMap()) }
            when (val result = registerUseCase(name, email, password, idType, idNumber, phoneNumber, profilePicUri)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, user = result.data.user, isLoggedIn = true)
                }
                is Resource.Error -> _uiState.update {
                    val fieldErrors = result.errors?.mapValues { e -> e.value.firstOrNull() ?: "" } ?: emptyMap()
                    it.copy(isLoading = false, error = result.message, fieldErrors = fieldErrors)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            logoutUseCase()
            _uiState.update { AuthUiState() }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }

    class Factory(
        private val loginUseCase: LoginUseCase,
        private val registerUseCase: RegisterUseCase,
        private val logoutUseCase: LogoutUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuthViewModel(loginUseCase, registerUseCase, logoutUseCase) as T
    }
}
