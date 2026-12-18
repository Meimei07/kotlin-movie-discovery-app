package com.example.moviediscovery.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.moviediscovery.navigation.AppRoutes

@Composable
fun AllMoviesScreen(
    navController: NavHostController,
    type: String,
    viewModel: HomeViewModel = viewModel(),
) {
    if(type.trim() == "") return

    val gridState = rememberLazyGridState()

    val nowPlayingState by viewModel.nowPlayingUiState.collectAsState()
    val nowPlayingMovies    = nowPlayingState.movies
    val isNowPlayingLoading = nowPlayingState.isLoading

    val popularState by viewModel.popularUiState.collectAsState()
    val popularMovies    = popularState.movies
    val isPopularLoading = popularState.isLoading

    // Load the first page once when the screen opens based on type
    LaunchedEffect(type) {
        when(type) {
            "now_playing" -> viewModel.fetchNowPlayingMovies()
            "popular" -> viewModel.fetchPopular()
        }
    }

    // Infinite scroll: watch the last visible item while scrolling,
    // and load the next page when it's near the end of the list.
    // Restarts when reviews.size changes so it checks against the new size.
    LaunchedEffect(
        gridState,
        nowPlayingMovies.size,
        popularMovies.size
    ) {
        // Turn the list's scroll state into a Flow that emits on every change
        snapshotFlow {
            // Index of the last item currently visible on screen (null if list is empty)
            gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisibleIndex -> // Runs each time that index changes
            // User is within the last 3 items -> time to load more
            if(type == "now_playing") {
                if (lastVisibleIndex != null && lastVisibleIndex >= nowPlayingMovies.size - 3) {
                    viewModel.fetchNowPlayingMovies() // Fetch next page (VM ignores it if already loading / no more pages)
                }
            } else if(type == "popular") {
                if (lastVisibleIndex != null && lastVisibleIndex >= popularMovies.size - 3) {
                    viewModel.fetchPopular() // Fetch next page (VM ignores it if already loading / no more pages)
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.event.collect { event ->
            when(event) {
                is HomeViewModel.UiEvent.NavigateToDetails -> {
                    navController.navigate(AppRoutes.MovieDetails(event.id))
                }
                is HomeViewModel.UiEvent.NavigateToAllMovies -> {
                    navController.navigate(AppRoutes.AllMovies(event.type))
                }
            }
        }
    }

    ProvideTextStyle(value = LocalTextStyle.current.copy(fontSize = 14.sp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(15.dp),
        ) {
            Column() {
                when(type) {
                    "now_playing" -> {
                        when {
                            // Error
                            nowPlayingState.error != null && nowPlayingMovies.isEmpty() -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "Error: ${nowPlayingState.error}",
                                        color = MaterialTheme.colorScheme.error
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(onClick = { viewModel.fetchNowPlayingMovies() }) {
                                        Text("Retry")
                                    }
                                }
                            }

                            // Loading
                            nowPlayingState.movies.isEmpty() -> { AllMoviesSkeleton() }

                            // Movie list
                            else -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    state = gridState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(nowPlayingMovies, key = { it.id }) {
                                        NowPlayingItem(it) {
                                            viewModel.onMovieClick(it.id)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "popular" -> {
                        when {
                            // Error
                            popularState.error != null && popularMovies.isEmpty() -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("Error: ${popularState.error}", color = MaterialTheme.colorScheme.error)

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(onClick = { viewModel.fetchPopular() }) {
                                        Text("Retry")
                                    }
                                }
                            }

                            // Loading
                            popularState.movies.isEmpty() -> { AllMoviesSkeleton() }

                            // Movie list
                            else -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    state = gridState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(popularMovies, key = { it.id }) {
                                        NowPlayingItem(it) {
                                            viewModel.onMovieClick(it.id)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (
                    (isNowPlayingLoading && nowPlayingMovies.isEmpty())
                    || (isPopularLoading && popularMovies.isEmpty())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}