package com.example.moviediscovery.ui.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.authApi
import com.example.moviediscovery.models.LoginModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import kotlin.time.Duration.Companion.milliseconds

data class LoginFormState(
    val email: String = "",
    val password: String = "",
)

data class UserState(
    val name: String = "",
    val email: String = "",
)

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    data class Error(val message: String?) : LoginUiState
}

sealed interface LogoutUiState {
    object Idle : LogoutUiState
    object Loading : LogoutUiState
    object Success : LogoutUiState
    data class Error(val message: String?) : LogoutUiState
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()

    private val _userInfoState = MutableStateFlow(UserState())
    val userInfoState: StateFlow<UserState> = _userInfoState.asStateFlow()

    private val _logoutUiState = MutableStateFlow<LogoutUiState>(LogoutUiState.Idle)
    val logoutUiState: StateFlow<LogoutUiState> = _logoutUiState.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()
    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _formState.update { it.copy(email = newEmail) }
    }

    fun onPasswordChange(newPassword: String) {
        _formState.update { it.copy(password = newPassword) }
    }

    fun handleLogin() {
        _uiState.value = LoginUiState.Loading
        _emailError.value = null
        _passwordError.value = null

        viewModelScope.launch {
            try {
                val payload = LoginModel(_formState.value.email, _formState.value.password)
                val res     = authApi.login(payload)

                if (res.success && !res.data?.token.isNullOrEmpty()) {
                    tokenManager.saveToken(res.data.token)
                    _uiState.value = LoginUiState.Success
                } else {
                    _uiState.value = LoginUiState.Error(res.message?.ifEmpty { "Login failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _emailError.value    = JSONObject(body).optJSONObject("errors")?.optJSONArray("email")?.optString(0)
                _passwordError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _uiState.value = LoginUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                _emailError.value    = null
                _passwordError.value = null
                _uiState.value       = LoginUiState.Idle
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun handleLogout() {
        _logoutUiState.value = LogoutUiState.Loading

        viewModelScope.launch {
            try {
                val token = tokenManager.getToken()

                if (token.isNullOrEmpty()) {
                    _logoutUiState.value = LogoutUiState.Error("Unauthenticated")
                } else {
                    val res = authApi.logout("Bearer $token")

                    if(res.success) {
                        tokenManager.clearToken()
                        _logoutUiState.value = LogoutUiState.Success
                    } else {
                        _logoutUiState.value = LogoutUiState.Error(res.message ?: "Logout failed")
                        Log.d("Logout", "Failed")
                    }
                }
            } catch (e: Exception) {
                _logoutUiState.value = LogoutUiState.Error(e.message ?: "Something went wrong")
                Log.d("Logout", "Failed")
            }
        }
    }

    suspend fun getUser(): Boolean {
        return try {
            val token = tokenManager.getToken()

            if (token.isNullOrEmpty()) {
                Log.d("Get user", "Unauthenticated")
                return false
            }

            val res = authApi.me("Bearer $token")

            if (res.success && res.data != null) {
                _userInfoState.update {
                    it.copy(
                        name = res.data.name,
                        email = res.data.email,
                    )
                }
                true
            } else false
        } catch (e: Exception) {
            Log.d("Get user", e.message ?: "Failed to get user")
            false
        }
    }
}
