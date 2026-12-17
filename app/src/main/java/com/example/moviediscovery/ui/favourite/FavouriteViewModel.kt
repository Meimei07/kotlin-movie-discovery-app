package com.example.moviediscovery.ui.favourite

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.userApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

data class FavouriteMovieRequest(@SerializedName("movie_id") val movieId: Int)

sealed interface FavouriteMovieUiState {
    object Idle : FavouriteMovieUiState
    object Loading : FavouriteMovieUiState
    data class Success(val isFavourite: Boolean) : FavouriteMovieUiState
    data class Error(val message: String?) : FavouriteMovieUiState
}

class FavouriteViewModel(application: Application): AndroidViewModel(application) {
    val tokenManager = TokenManager(application)

    private val _favouriteMovieUiState = MutableStateFlow<FavouriteMovieUiState>(
        FavouriteMovieUiState.Idle)
    val favouriteMovieUiState: StateFlow<FavouriteMovieUiState> = _favouriteMovieUiState.asStateFlow()

    fun addFavouriteMovie(movieId: Int) {
        _favouriteMovieUiState.value = FavouriteMovieUiState.Loading

        viewModelScope.launch {
            val token = tokenManager.getToken()

            try {
                val res = userApi.addFavouriteMovie(
                    "Bearer $token",
                    FavouriteMovieRequest(movieId),
                )

                if(res.success) {
                    _favouriteMovieUiState.value = FavouriteMovieUiState.Success(res.data?.isFavourite == true)
                } else {
                    _favouriteMovieUiState.value = FavouriteMovieUiState.Error(res.message ?: "Add favourite movie failed")
                }
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()

                _favouriteMovieUiState.value = FavouriteMovieUiState.Error(JSONObject(body).optJSONObject("errors")?.optJSONArray("movie_id")?.optString(0))

                // val msg = JSONObject(body).optString("message", "Request failed")
                // _favouriteMovieUiState.value = FavouriteMovieUiState.Error(msg ?: "Something went wrong")
            } catch (e: Exception) {
                _favouriteMovieUiState.value = FavouriteMovieUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun resetFavouriteMovieUiState() {
        _favouriteMovieUiState.value = FavouriteMovieUiState.Idle
    }
}