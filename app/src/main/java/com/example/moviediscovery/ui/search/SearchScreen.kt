package com.example.moviediscovery.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.moviediscovery.R
import com.example.moviediscovery.navigation.AppRoutes
import com.example.moviediscovery.ui.home.NowPlayingItem

@Composable
fun SearchScreen(
    navController: NavHostController,
    viewModel: SearchViewModel = viewModel(),
) {
    val gridState = rememberLazyGridState()
    val state     = viewModel.uiState.collectAsState()
    val movies    = state.value.movies
    val isLoading = state.value.isLoading

    // Query lives in the ViewModel, so it's restored when coming back from movie details
    val searchQuery by viewModel.query.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.event.collect { event ->
            when(event) {
                is SearchViewModel.UiEvent.NavigateToDetails -> {
                    navController.navigate(AppRoutes.MovieDetails(event.id))
                }
            }
        }
    }

    // Infinite scroll: watch the last visible item while scrolling,
    // and load the next page when it's near the end of the list.
    // Restarts when reviews.size changes so it checks against the new size.
    LaunchedEffect(gridState, movies.size) {
        // Turn the list's scroll state into a Flow that emits on every change
        snapshotFlow {
            // Index of the last item currently visible on screen (null if list is empty)
            gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisibleIndex -> // Runs each time that index changes
            // User is within the last 3 items -> time to load more
            if (lastVisibleIndex != null && lastVisibleIndex >= movies.size - 3) {
                viewModel.loadMore() // Fetch next page (VM ignores it if already loading / no more pages)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        SearchBar(searchQuery) {
            viewModel.search(it)
        }

        ProvideTextStyle(value = LocalTextStyle.current.copy(fontSize = 14.sp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(15.dp),
            ) {
                Column() {
                    // scrollable 2-grid column
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(movies, key = { it.id }) {
                            NowPlayingItem(it) {
                                viewModel.onMovieClick(it.id)
                            }
                        }
                    }

                    if (isLoading && movies.isEmpty()) {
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

                // First load: centered on the whole screen, drawn on top of the list
//                if (isLoading && movies.isEmpty()) {
//                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
//                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Box(modifier = Modifier.padding(top = 25.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Search movies...", color = Color.LightGray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Red,
                unfocusedBorderColor = Color.Gray,
                disabledBorderColor = Color.LightGray,
                errorBorderColor = Color.Yellow,
            ),
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = "search icon",
                    tint = Color.LightGray,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = "clear icon",
                            tint = Color.LightGray,
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
        )
    }
}