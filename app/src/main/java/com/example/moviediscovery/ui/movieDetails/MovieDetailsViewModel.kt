package com.example.moviediscovery.ui.movieDetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.models.MovieDetailsModel
import com.example.moviediscovery.apiService.movieApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

sealed interface MovieDetailsUiState {
    object Loading: MovieDetailsUiState
    data class Success(val data: MovieDetailsModel): MovieDetailsUiState
    data class Error(@SerializedName("status_message") val message: String): MovieDetailsUiState
}

class MovieDetailsViewModel: ViewModel() {

    sealed interface UiEvent {
        data class NavigateToAllReviews(val movieId: Int): UiEvent
        data class NavigateToAllCasts(val movieId: Int): UiEvent
        data class NavigateToAllCrews(val movieId: Int): UiEvent
    }

    private val _uiState = MutableStateFlow<MovieDetailsUiState>(MovieDetailsUiState.Loading)
    val uiState: StateFlow<MovieDetailsUiState> = _uiState.asStateFlow()

    private val _event = Channel<UiEvent>()
    val event = _event.receiveAsFlow()

    fun fetchMovieDetails(id: Int) {
        _uiState.value = MovieDetailsUiState.Loading

        viewModelScope.launch {
            try {
                val res = movieApi.getMovieDetails(id)
                val movieDetails = MovieDetailsModel(
                    id = id,
                    title = res.title,
                    overview = res.overview,
                    genres = res.genres,
                    duration = res.duration,
                    backdropPath = res.backdropPath,
                    posterPath = res.posterPath,
                    releasedDate = res.releasedDate,
                    rating = res.rating,
                    casts = res.credits?.cast ?: emptyList(),
                    crews = res.credits?.crew?.filter { c ->
                        c.job.contains("Producer") || c.job.contains("Director") || c.job.contains("Writer")
                    } ?: emptyList(),
                    trailer = res.videos?.results?.find { v -> v.type == "Trailer" && v.site == "YouTube" }?.key ?: "",
                    budget = res.budget,
                    revenue = res.revenue,
                    reviews = res.reviews?.results ?: emptyList(),
                )
                _uiState.value = MovieDetailsUiState.Success(movieDetails)
                Log.d("Fetch details", "details: " + res.title)
            } catch (e: Exception) {
                Log.e("Fetch", e.message.toString())
                _uiState.value = MovieDetailsUiState.Error("Failed to fetch movie details: " + e.message)
            }
        }
    }

    fun onAllReviewsClick(movieId: Int) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToAllReviews(movieId))
        }
    }

    fun onAllCastsClick(movieId: Int) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToAllCasts(movieId))
        }
    }

    fun onAllCrewsClick(movieId: Int) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToAllCrews(movieId))
        }
    }
}