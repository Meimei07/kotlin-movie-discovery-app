package com.example.moviediscovery.ui.credit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.apiService.CreditResponse
import com.example.moviediscovery.apiService.movieApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CreditUiState {
    object Loading: CreditUiState
    data class Success(val data: CreditResponse): CreditUiState
    data class Error(@SerializedName("status_message") val message: String): CreditUiState
}

class CreditViewModel: ViewModel() {
    private val _uiState = MutableStateFlow<CreditUiState>(CreditUiState.Loading)
    val uiState: StateFlow<CreditUiState> = _uiState.asStateFlow()

    fun fetchCredits(movieId: Int) {
        _uiState.value = CreditUiState.Loading

        viewModelScope.launch {
            try {
                val res = movieApi.getCredits(movieId)
                _uiState.value = CreditUiState.Success(res)
            } catch (e: Exception) {
                Log.e("Failed to fetch credit", e.message.toString())
                _uiState.value = CreditUiState.Error("Failed to fetch credit: " + e.message)
            }
        }
    }
}