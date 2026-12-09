package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun getUsername(): String = repository.getUsername() ?: "Pengguna"

    fun resetState() {
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.login(email.trim(), password)
                if (response.isSuccessful && response.body()?.token != null) {
                    val body = response.body()!!
                    val username = body.user?.username ?: email.trim()
                    repository.saveSession(body.token!!, username)
                    _uiState.value = AuthUiState(
                        isLoginSuccess = true,
                        successMessage = body.message
                    )
                } else {
                    val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Login gagal")
                    _uiState.value = AuthUiState(errorMessage = errorMsg)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = "Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"
                )
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanUsername.length < 3 || cleanUsername.contains(" ")) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Username minimal 3 karakter dan tidak boleh mengandung spasi"
            )
            return
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.value = _uiState.value.copy(errorMessage = "Format email tidak valid")
            return
        }
        if (password.length < 8) {
            _uiState.value = _uiState.value.copy(errorMessage = "Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.register(cleanUsername, cleanEmail, password)
                if (response.isSuccessful) {
                    _uiState.value = AuthUiState(
                        isRegisterSuccess = true,
                        successMessage = response.body()?.message ?: "Registrasi berhasil, silakan login"
                    )
                } else {
                    val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal")
                    _uiState.value = AuthUiState(errorMessage = errorMsg)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = "Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi"}"
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }

    private fun parseErrorMessage(errorBody: String?, defaultMessage: String): String {
        if (errorBody.isNullOrBlank()) return defaultMessage
        return try {
            val json = JSONObject(errorBody)
            when {
                json.has("message") -> json.getString("message")
                json.has("errors") -> {
                    val errors = json.getJSONArray("errors")
                    if (errors.length() > 0) errors.getJSONObject(0).getString("msg") else defaultMessage
                }
                else -> defaultMessage
            }
        } catch (e: Exception) {
            defaultMessage
        }
    }

    companion object {
        fun provideFactory(repository: TernakRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(repository) as T
                }
            }
    }
}