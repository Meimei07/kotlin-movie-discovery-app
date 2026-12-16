package com.example.moviediscovery.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.userApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DeleteAccountUiState {
    object Idle : DeleteAccountUiState
    object Loading : DeleteAccountUiState
    object Success : DeleteAccountUiState
    data class Error(val message: String?) : DeleteAccountUiState
}

class ProfileViewModel(application: Application): AndroidViewModel(application) {
    val tokenManager = TokenManager(application)

    private val _deleteAccountUiState = MutableStateFlow<DeleteAccountUiState>(DeleteAccountUiState.Idle)
    val deleteAccountUiState: StateFlow<DeleteAccountUiState> = _deleteAccountUiState.asStateFlow()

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

    fun resetDeleteAccountUiState() {
        _deleteAccountUiState.value = DeleteAccountUiState.Idle
    }
}