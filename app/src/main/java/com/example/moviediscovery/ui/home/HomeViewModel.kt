package com.example.moviediscovery.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.GenreResponse
import com.example.moviediscovery.models.MovieModel
import com.example.moviediscovery.movieApi
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NowPlayingUiState(
    val movies: List<MovieModel> = emptyList(),
    val isLoading: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
)

data class PopularUiState(
    val movies: List<MovieModel> = emptyList(),
    val isLoading: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
)

sealed interface GenreUiState {
    object Loading: GenreUiState
    data class Success(val data: GenreResponse): GenreUiState
    data class Error(@SerializedName("status_message") val message: String): GenreUiState
}

class HomeViewModel: ViewModel() {

    sealed interface UiEvent {
        data class NavigateToDetails(val id: Int): UiEvent
        data class NavigateToAllMovies(val type: String): UiEvent
    }

    private val _nowPlayingUiState = MutableStateFlow(NowPlayingUiState())
    val nowPlayingUiState: StateFlow<NowPlayingUiState> = _nowPlayingUiState.asStateFlow()
    private var nowPlayingCurrentPage = 1

    private val _popularUiState = MutableStateFlow(PopularUiState())
    val popularUiState: StateFlow<PopularUiState> = _popularUiState.asStateFlow()
    private var popularCurrentPage = 1

    private val _genreUiState = MutableStateFlow<GenreUiState>(GenreUiState.Loading)
    val genreUiState: StateFlow<GenreUiState> = _genreUiState.asStateFlow()

    private val _event = Channel<UiEvent>()
    val event = _event.receiveAsFlow()

    init {
        fetchGenre()
        fetchNowPlayingMovies()
        fetchPopular()
    }

    fun fetchNowPlayingMovies() {
        val state = _nowPlayingUiState.value
        if (state.isLoading || !state.hasMore) return

        _nowPlayingUiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val res = movieApi.getNowPlaying(nowPlayingCurrentPage, "117006a59d13e8c8c5a2f440b87f501e");

                nowPlayingCurrentPage++
                _nowPlayingUiState.update {
                    it.copy(
                        // Prevent duplicate movie, that may on different pages
                        movies = (it.movies + res.results).distinctBy { it.id },
                        isLoading = false,
                        hasMore = nowPlayingCurrentPage <= res.totalPages,
                    )
                }
            } catch (e: Exception) {
                Log.e("Failed to fetch now playing", e.message.toString())
                _nowPlayingUiState.update {
                    it.copy(isLoading = false, error = "Failed to fetch now playing" + e.message)
                }
            }
        }
    }

    fun fetchPopular() {
        val state = _popularUiState.value
        if(state.isLoading || !state.hasMore) return

        _popularUiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val res = movieApi.getPopular(popularCurrentPage, "117006a59d13e8c8c5a2f440b87f501e");

                popularCurrentPage++
                _popularUiState.update {
                    it.copy(
                        // Prevent duplicate movie, that may on different pages
                        movies = (it.movies + res.results).distinctBy { it.id },
                        isLoading = false,
                        hasMore = popularCurrentPage <= res.totalPages,
                    )
                }
            } catch (e: Exception) {
                Log.e("Failed to fetch popular", e.message.toString())
                _popularUiState.update {
                    it.copy(isLoading = false, error = "Failed to fetch popular" + e.message)
                }
            }
        }
    }

    fun fetchGenre() {
        _genreUiState.value = GenreUiState.Loading

        viewModelScope.launch {
            try {
                val res = movieApi.getGenres("117006a59d13e8c8c5a2f440b87f501e")
                _genreUiState.value = GenreUiState.Success(res)
            } catch (e: Exception) {
                Log.e("Failed to fetch genre", e.message.toString())
                _genreUiState.value = GenreUiState.Error("Failed to fetch genre: " + e.message)
            }
        }
    }

    fun onMovieClick(id: Int) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToDetails(id))
        }
    }

    fun onAllMoviesClick(type: String) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToAllMovies(type))
        }
    }
}