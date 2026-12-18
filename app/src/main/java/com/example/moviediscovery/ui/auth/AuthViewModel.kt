package com.example.moviediscovery.ui.auth

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.apiService.authApi
import com.example.moviediscovery.models.LoginModel
import com.example.moviediscovery.models.RegisterModel
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import kotlin.text.ifEmpty
import kotlin.time.Duration.Companion.milliseconds

sealed interface RegisterUiState {
    object Idle : RegisterUiState
    object Loading : RegisterUiState
    object Success : RegisterUiState
    data class Error(val message: String?) : RegisterUiState
}

data class UserState(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    @SerializedName("favourite_movie_ids") val movieIds: List<Int> = emptyList(),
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

class AuthViewModel(application: Application): AndroidViewModel(application) {
    val tokenManager = TokenManager(application)

    // Register
    private val _registerUiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val registerUiState: StateFlow<RegisterUiState> = _registerUiState.asStateFlow()

    private val _registerFormState = MutableStateFlow(RegisterModel())
    val registerFormState: StateFlow<RegisterModel> = _registerFormState.asStateFlow()

    // Login
    private val _loginUiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    private val _loginFormState = MutableStateFlow(LoginModel())
    val loginFormState: StateFlow<LoginModel> = _loginFormState.asStateFlow()

    // User info
    private val _userInfoState = MutableStateFlow(UserState())
    val userInfoState: StateFlow<UserState> = _userInfoState.asStateFlow()

    // Logout
    private val _logoutUiState = MutableStateFlow<LogoutUiState>(LogoutUiState.Idle)
    val logoutUiState: StateFlow<LogoutUiState> = _logoutUiState.asStateFlow()

    // Error message fields
    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()
    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()
    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    fun onNameChange(newName: String) {
        _registerFormState.update { it.copy(name = newName) }
    }

    fun onEmailChange(newEmail: String, isLogin: Boolean = true) {
        if(isLogin) _loginFormState.update { it.copy(email = newEmail) }
        else _registerFormState.update { it.copy(email = newEmail) }
    }

    fun onPasswordChange(newPassword: String, isLogin: Boolean = true) {
        if(isLogin) _loginFormState.update { it.copy(password = newPassword) }
        else _registerFormState.update { it.copy(password = newPassword) }
    }

    fun handleRegister() {
        if(_registerFormState.value.name.isEmpty()) {
            _nameError.value = "Name is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _nameError.value = null
            }
        }
        if(_registerFormState.value.email.isEmpty()) {
            _emailError.value = "Email is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _emailError.value = null
            }
        }
        if(_registerFormState.value.password.isEmpty()) {
            _passwordError.value = "Password is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _passwordError.value = null
            }
            return
        }

        _registerUiState.value = RegisterUiState.Loading
        resetErrorFields()

        viewModelScope.launch {
            try {
                val form    = _registerFormState.value
                val payload = RegisterModel(form.name, form.email, form.password)
                val res     = authApi.register(payload)

                if (res.success && !res.data?.token.isNullOrEmpty()) {
                    tokenManager.saveToken(res.data.token)

                    _logoutUiState.value   = LogoutUiState.Idle
                    _registerUiState.value = RegisterUiState.Success
                    resetRegisterForm()
                } else {
                    _registerUiState.value = RegisterUiState.Error(res.message?.ifEmpty { "Register failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _nameError.value     = JSONObject(body).optJSONObject("errors")?.optJSONArray("name")?.optString(0)
                _emailError.value    = JSONObject(body).optJSONObject("errors")?.optJSONArray("email")?.optString(0)
                _passwordError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _registerUiState.value = RegisterUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                resetErrorFields()
                _registerUiState.value = RegisterUiState.Idle
            } catch (e: Exception) {
                _registerUiState.value = RegisterUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun handleLogin() {
        if(_loginFormState.value.email.isEmpty()) {
            _emailError.value = "Email is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _emailError.value = null
            }
        }
        if(_loginFormState.value.password.isEmpty()) {
            _passwordError.value = "Password is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _passwordError.value = null
            }
            return
        }

        _loginUiState.value  = LoginUiState.Loading
        resetErrorFields()

        viewModelScope.launch {
            try {
                val form    = _loginFormState.value
                val payload = LoginModel(form.email, form.password)
                val res     = authApi.login(payload)

                if (res.success && !res.data?.token.isNullOrEmpty()) {
                    tokenManager.saveToken(res.data.token)

                    _logoutUiState.value = LogoutUiState.Idle
                    _loginUiState.value  = LoginUiState.Success
                    resetLoginForm()
                } else {
                    _loginUiState.value = LoginUiState.Error(res.message?.ifEmpty { "Login failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _emailError.value    = JSONObject(body).optJSONObject("errors")?.optJSONArray("email")?.optString(0)
                _passwordError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _loginUiState.value = LoginUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                resetErrorFields()
                _loginUiState.value  = LoginUiState.Idle
            } catch (e: Exception) {
                _loginUiState.value = LoginUiState.Error(e.message ?: "Something went wrong")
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

                        _logoutUiState.value    = LogoutUiState.Success
                        _registerUiState.value  = RegisterUiState.Idle
                        _loginUiState.value     = LoginUiState.Idle
                    } else {
                        _logoutUiState.value = LogoutUiState.Error(res.message ?: "Logout failed")
                        Log.d("AuthViewModel", "Logout failed")
                    }
                }
            } catch (e: Exception) {
                _logoutUiState.value = LogoutUiState.Error(e.message ?: "Something went wrong")
                Log.d("AuthViewModel", "Logout failed")
            }
        }
    }

    suspend fun getUser(): Boolean {
        return try {
            val token = tokenManager.getToken()
            Log.d("AuthViewModel", "getUser token: $token")

            if (token.isNullOrEmpty()) {
                Log.d("AuthViewModel", "getUser: Unauthenticated (token is null or empty)")
                return false
            }

            val res = authApi.me("Bearer $token")

            if (res.success && res.data != null) {
                _userInfoState.update {
                    it.copy(
                        id = res.data.id,
                        name = res.data.name,
                        email = res.data.email,
                        movieIds = res.data.movieIds,
                    )
                }
                true
            } else {
                Log.d("AuthViewModel", "getUser failed: ${res.message}")
                false
            }
        } catch (e: Exception) {
            Log.e("AuthViewModel", "getUser exception: ${e.message}", e)
            false
        }
    }

    fun resetRegisterForm() {
        _registerFormState.value = RegisterModel()
    }

    fun resetLoginForm() {
        _loginFormState.value = LoginModel()
    }

    fun resetErrorFields() {
        _nameError.value     = null
        _emailError.value    = null
        _passwordError.value = null
    }

    fun resetUiStates() {
        _registerUiState.value = RegisterUiState.Idle
        _loginUiState.value    = LoginUiState.Idle
        _logoutUiState.value   = LogoutUiState.Idle
    }
}