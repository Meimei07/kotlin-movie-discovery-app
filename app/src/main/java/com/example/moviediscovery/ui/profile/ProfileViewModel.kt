package com.example.moviediscovery.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.apiService.userApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import kotlin.time.Duration.Companion.milliseconds

sealed interface DeleteAccountUiState {
    object Idle : DeleteAccountUiState
    object Loading : DeleteAccountUiState
    object Success : DeleteAccountUiState
    data class Error(val message: String?) : DeleteAccountUiState
}

data class UpdateNameRequest(val name: String)

sealed interface UpdateNameUiState {
    object Idle : UpdateNameUiState
    object Loading : UpdateNameUiState
    object Success : UpdateNameUiState
    data class Error(val message: String?) : UpdateNameUiState
}

data class ChangePasswordRequest(
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirm: String
)

sealed interface ChangePasswordUiState {
    object Idle : ChangePasswordUiState
    object Loading : ChangePasswordUiState
    object Success : ChangePasswordUiState
    data class Error(val message: String?) : ChangePasswordUiState
}

class ProfileViewModel(application: Application): AndroidViewModel(application) {
    val tokenManager = TokenManager(application)

    private val _deleteAccountUiState = MutableStateFlow<DeleteAccountUiState>(DeleteAccountUiState.Idle)
    val deleteAccountUiState: StateFlow<DeleteAccountUiState> = _deleteAccountUiState.asStateFlow()

    private val _updateNameUiState = MutableStateFlow<UpdateNameUiState>(UpdateNameUiState.Idle)
    val updateNameUiState: StateFlow<UpdateNameUiState> = _updateNameUiState.asStateFlow()

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()

    private val _changePasswordUiState = MutableStateFlow<ChangePasswordUiState>(
        ChangePasswordUiState.Idle)
    val changePasswordUiState: StateFlow<ChangePasswordUiState> = _changePasswordUiState.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _confirmPasswordError = MutableStateFlow<String?>(null)
    val confirmPasswordError: StateFlow<String?> = _confirmPasswordError.asStateFlow()

    fun onNameChange(newName: String) {
        _name.value = newName
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun onConfirmPasswordChange(newConfirmPassword: String) {
        _confirmPassword.value = newConfirmPassword
    }

    fun updateName() {
        if(_name.value.isEmpty()) {
            _nameError.value = "Name is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _nameError.value = null
            }
            return
        }

        _updateNameUiState.value = UpdateNameUiState.Loading

        viewModelScope.launch {
            val token = tokenManager.getToken()

            try {
                val res = userApi.updateUser(
                    "Bearer $token",
                    UpdateNameRequest(_name.value),
                )

                if(res.success) {
                    _updateNameUiState.value = UpdateNameUiState.Success
                } else {
                    _updateNameUiState.value = UpdateNameUiState.Error(res.message ?: "Update name failed")
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _nameError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("name")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _updateNameUiState.value = UpdateNameUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                _nameError.value = null
                _updateNameUiState.value = UpdateNameUiState.Idle
            } catch (e: Exception) {
                _updateNameUiState.value = UpdateNameUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun deleteAccount() {
        _deleteAccountUiState.value = DeleteAccountUiState.Loading

        viewModelScope.launch {
            val token = tokenManager.getToken()

            try {
                val res = userApi.deleteUser("Bearer $token")

                if(res.success) {
                    _deleteAccountUiState.value = DeleteAccountUiState.Success
                } else {
                    _deleteAccountUiState.value = DeleteAccountUiState.Error(res.message ?: "Delete account failed")
                }
            } catch (e: Exception) {
                _deleteAccountUiState.value = DeleteAccountUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun changePassword() {
        if(_password.value.isEmpty()) {
            _passwordError.value = "New password is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _passwordError.value = null
            }
        }
        if(_confirmPassword.value.isEmpty()) {
            _confirmPasswordError.value = "Confirm password is required."

            viewModelScope.launch {
                delay(5000.milliseconds)
                _confirmPasswordError.value = null
            }
            return
        }

        _changePasswordUiState.value = ChangePasswordUiState.Loading
        _passwordError.value = null
        _confirmPasswordError.value = null

        viewModelScope.launch {
            val token = tokenManager.getToken()

            try {
                val payload = ChangePasswordRequest(
                    _password.value,
                    _confirmPassword.value,
                )
                val res = userApi.updateUser("Bearer $token", payload)

                if(res.success) {
                    _changePasswordUiState.value = ChangePasswordUiState.Success
                } else {
                    _changePasswordUiState.value = ChangePasswordUiState.Error(res.message?.ifEmpty { "Change password failed" })
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _passwordError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password")?.optString(0)
                _confirmPasswordError.value = JSONObject(body).optJSONObject("errors")?.optJSONArray("password_confirmation")?.optString(0)

                val msg = JSONObject(body).optString("message", "Request failed")
                _changePasswordUiState.value = ChangePasswordUiState.Error(msg ?: "Something went wrong")

                delay(5000.milliseconds)
                _passwordError.value = null
                _confirmPasswordError.value = null
                _changePasswordUiState.value = ChangePasswordUiState.Idle
            } catch (e: Exception) {
                _changePasswordUiState.value = ChangePasswordUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun resetUpdateNameUiState() {
        _updateNameUiState.value = UpdateNameUiState.Idle
    }

    fun resetDeleteAccountUiState() {
        _deleteAccountUiState.value = DeleteAccountUiState.Idle
    }

    fun resetPasswordFields() {
        _password.value = ""
        _confirmPassword.value = ""
    }

    fun resetChangePasswordUiState() {
        _changePasswordUiState.value = ChangePasswordUiState.Idle
    }
}