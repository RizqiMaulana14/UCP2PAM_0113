package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = repositoryAuth.tokenFlow
        .map { token -> !token.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val username: StateFlow<String> = repositoryAuth.usernameFlow
        .map { it.orEmpty() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isLoginSuccess = false)
            val result = repositoryAuth.login(trimmedEmail, password)
            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    isLoginSuccess = true,
                    successMessage = it.message
                )
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Login gagal"
                )
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()

        val validationError = when {
            trimmedUsername.length < 3 -> "Username minimal 3 karakter"
            trimmedUsername.contains(" ") -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isRegisterSuccess = false)
            val result = repositoryAuth.register(trimmedUsername, trimmedEmail, password)
            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    isRegisterSuccess = true,
                    successMessage = it.message
                )
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Registrasi gagal"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repositoryAuth.logout()
            resetState()
        }
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun resetState() {
        uiState = AuthUiState()
    }
}
