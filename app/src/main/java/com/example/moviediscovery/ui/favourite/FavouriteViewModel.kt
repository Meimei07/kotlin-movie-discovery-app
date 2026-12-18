package com.example.moviediscovery.ui.favourite

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.TokenManager
import com.example.moviediscovery.models.MovieDetailsModel
import com.example.moviediscovery.apiService.movieApi
import com.example.moviediscovery.apiService.userApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

sealed interface AllFavouriteMoviesUiState {
    object Idle : AllFavouriteMoviesUiState
    object Loading : AllFavouriteMoviesUiState
    object Success : AllFavouriteMoviesUiState
    data class Error(val message: String?) : AllFavouriteMoviesUiState
}

data class FavouriteMovieRequest(@SerializedName("movie_id") val movieId: Int)

sealed interface FavouriteMovieUiState {
    object Idle : FavouriteMovieUiState
    object Loading : FavouriteMovieUiState
    data class Success(val isFavourite: Boolean) : FavouriteMovieUiState
    data class Error(val message: String?) : FavouriteMovieUiState
}

class FavouriteViewModel(application: Application): AndroidViewModel(application) {

    sealed interface UiEvent {
        data class NavigateToDetails(val id: Int): UiEvent
    }

    val tokenManager = TokenManager(application)

    private val _favouriteMovieUiState = MutableStateFlow<FavouriteMovieUiState>(
        FavouriteMovieUiState.Idle)
    val favouriteMovieUiState: StateFlow<FavouriteMovieUiState> = _favouriteMovieUiState.asStateFlow()

    private val _allFavouriteMoviesUiState = MutableStateFlow<AllFavouriteMoviesUiState>(
        AllFavouriteMoviesUiState.Idle)
    val allFavouriteMoviesUiState: StateFlow<AllFavouriteMoviesUiState> = _allFavouriteMoviesUiState.asStateFlow()

    private val _allFavourites = MutableStateFlow<List<MovieDetailsModel>>(emptyList())
    val allFavourites: StateFlow<List<MovieDetailsModel>> = _allFavourites.asStateFlow()

    private val _event = Channel<UiEvent>()
    val event = _event.receiveAsFlow()

    fun getAllFavouriteMovies(movieIds: List<Int>) {
        if (movieIds.isEmpty()) {
            _allFavourites.value = emptyList()
            _allFavouriteMoviesUiState.value = AllFavouriteMoviesUiState.Success
            return
        }

        _allFavouriteMoviesUiState.value = AllFavouriteMoviesUiState.Loading

        viewModelScope.launch {
            try {
                val movies = movieIds.map { id ->
                    val res = movieApi.getMovieById(id)
                    MovieDetailsModel(
                        id = res.id,
                        title = res.title,
                        genres = res.genres,
                        releasedDate = res.releasedDate,
                        rating = res.rating,
                        posterPath = res.posterPath,
                        backdropPath = res.backdropPath,
                    )
                }
                _allFavourites.value = movies
                _allFavouriteMoviesUiState.value = AllFavouriteMoviesUiState.Success
            } catch (e: Exception) {
                _allFavouriteMoviesUiState.value = AllFavouriteMoviesUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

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

    fun onMovieClick(id: Int) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToDetails(id))
        }
    }
}