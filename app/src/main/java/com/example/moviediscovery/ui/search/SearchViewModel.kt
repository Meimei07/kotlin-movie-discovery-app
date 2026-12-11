package com.example.moviediscovery.ui.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.models.MovieModel
import com.example.moviediscovery.movieApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class SearchUiState(
    val movies: List<MovieModel> = emptyList(),
    val isLoading: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
)

class SearchViewModel: ViewModel() {

    sealed interface UiEvent {
        data class NavigateToDetails(val id: Int): UiEvent
    }

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    private var currentPage = 1

    private val _event = Channel<UiEvent>()
    val event = _event.receiveAsFlow()

    // Text in the search bar. Kept in the ViewModel so it survives
    // navigating to movie details and back.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private var currentQuery = ""
    private var searchJob: Job? = null

    // Called when the text changes: reset everything and start over
    fun search(query: String) {
        _query.value = query

        // Same search as before (e.g. only a trailing space was typed): keep current results
        if (query.trim() == currentQuery) return

        searchJob?.cancel()                 // drop the request for the previous query
        currentQuery = query.trim()
        currentPage = 1

        if (currentQuery.isEmpty()) {
            _uiState.value = SearchUiState(hasMore = false)
            return
        }

        _uiState.value = SearchUiState(isLoading = true)
        searchJob = viewModelScope.launch {
            delay(400)                      // debounce: wait until the user stops typing
            loadPage()
        }
    }

    // Called by infinite scroll
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || !state.hasMore || currentQuery.isEmpty()) return

        _uiState.update { it.copy(isLoading = true, error = null) }
        searchJob = viewModelScope.launch { loadPage() }
    }

    private suspend fun loadPage() {
        try {
            val res = movieApi.searchMovie(currentQuery, currentPage, "117006a59d13e8c8c5a2f440b87f501e")

            currentPage++
            _uiState.update {
                it.copy(
                    movies = (it.movies + res.results).distinctBy { m -> m.id },
                    isLoading = false,
                    hasMore = currentPage <= res.totalPages,
                )
            }
        } catch (e: CancellationException) {
            throw e                         // cancelled because a newer query started
        } catch (e: Exception) {
            Log.e("Search", "Failed to search movie", e)
            _uiState.update { it.copy(isLoading = false, error = "Failed to search movie: ${e.message}") }
        }
    }

    fun onMovieClick(id: Int) {
        viewModelScope.launch {
            _event.send(UiEvent.NavigateToDetails(id))
        }
    }
}