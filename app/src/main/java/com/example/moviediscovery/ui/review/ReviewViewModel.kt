package com.example.moviediscovery.ui.review

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviediscovery.models.ReviewModel
import com.example.moviediscovery.movieApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.plus

data class ReviewUiState(
    val reviews: List<ReviewModel> = emptyList(),
    val isLoading: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
    val count: Int = 0,
)

class ReviewViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private var currentPage = 1

    fun fetchReviews(movieId: Int) {
        val state = _uiState.value
        if (state.isLoading || !state.hasMore) return

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val res = movieApi.getReviews(movieId, currentPage, "117006a59d13e8c8c5a2f440b87f501e")

                currentPage++
                _uiState.update {
                    it.copy(
                        reviews = it.reviews + res.results,
                        isLoading = false,
                        hasMore = currentPage <= res.totalPages,
                        count = res.totalResults,
                    )
                }
            } catch (e: Exception) {
                Log.e("Failed to fetch reviews:", e.message.toString())
                _uiState.update { it.copy(isLoading = false, error = "Failed to fetch reviews: " + e.message) }
            }
        }
    }
}