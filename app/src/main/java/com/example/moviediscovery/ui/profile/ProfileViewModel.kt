package com.example.moviediscovery.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.userApi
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

    fun onNameChange(newName: String) {
        _name.value = newName
    }

    fun updateName(id: String) {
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
                    id,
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

    fun deleteAccount(id: String) {
        _deleteAccountUiState.value = DeleteAccountUiState.Loading

        viewModelScope.launch {
            val token = tokenManager.getToken()

            try {
                val res = userApi.deleteUser(id, "Bearer $token")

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

    fun resetUpdateNameUiState() {
        _updateNameUiState.value = UpdateNameUiState.Idle
    }

    fun resetDeleteAccountUiState() {
        _deleteAccountUiState.value = DeleteAccountUiState.Idle
    }
}