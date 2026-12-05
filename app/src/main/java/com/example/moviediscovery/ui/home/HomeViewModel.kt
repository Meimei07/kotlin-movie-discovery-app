package com.example.moviediscovery.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.MovieResponse
import com.example.moviediscovery.movieApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NowPlayingUiState {
    object Loading: NowPlayingUiState
    data class Success(val data: MovieResponse): NowPlayingUiState
    data class Error(@SerializedName("status_message") val message: String): NowPlayingUiState
}

class HomeViewModel: ViewModel() {
    private val _uiState = MutableStateFlow<NowPlayingUiState>(NowPlayingUiState.Loading)
    val uiState: StateFlow<NowPlayingUiState> = _uiState.asStateFlow()

    init {
        fetchNowPlayingMovies()
    }

    fun fetchNowPlayingMovies() {
        _uiState.value = NowPlayingUiState.Loading

        viewModelScope.launch {
            try {
                val res = movieApi.getNowPlaying(1, "117006a59d13e8c8c5a2f440b87f501e");
                _uiState.value = NowPlayingUiState.Success(res)
            } catch (e: Exception) {
                Log.e("Failed to fetch now playing", e.message.toString())
                _uiState.value = NowPlayingUiState.Error("Failed to fetch now playing: " + e.message)
            }
        }
    }
}