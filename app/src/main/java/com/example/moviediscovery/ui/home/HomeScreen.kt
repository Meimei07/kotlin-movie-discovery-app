package com.example.moviediscovery.ui.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.moviediscovery.R
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.auth.LogoutUiState

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val homeViewModel: HomeViewModel = viewModel()
    val nowPlayingState by homeViewModel.nowPlayingUiState.collectAsState()
    val popularState by homeViewModel.popularUiState.collectAsState()
    val genreState by homeViewModel.genreUiState.collectAsState()
    val genres = (genreState as? GenreUiState.Success)?.data?.genres.orEmpty()

    val userState by authViewModel.userInfoState.collectAsState()
    val logoutUiState by authViewModel.logoutUiState.collectAsState()

    LaunchedEffect(logoutUiState) {
        when(logoutUiState) {
            is LogoutUiState.Success -> {
                authViewModel.resetUiStates()
                navController.navigate("login") {
                    popUpTo("main") { inclusive = true }
                }
            }
            is LogoutUiState.Error ->
                Toast.makeText(context, (logoutUiState as LogoutUiState.Error).message, Toast.LENGTH_SHORT).show()
            else -> return@LaunchedEffect
        }
    }

    LaunchedEffect(homeViewModel) {
        homeViewModel.event.collect { event ->
            when(event) {
                is HomeViewModel.UiEvent.NavigateToDetails -> {
                    navController.navigate("movie-details/${event.id}")
                }
                is HomeViewModel.UiEvent.NavigateToAllMovies -> {
                    navController.navigate("all-movies/${event.type}")
                }
            }
        }
    }

    // LazyColumn so the screen can scroll. A plain Column can't scroll,
    // so the Popular list would be cut off at the bottom.
    LazyColumn(modifier = modifier.statusBarsPadding()) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.profile),
                        contentDescription = "User profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(60.dp).clip(CircleShape)
                    )

                    Column(
                        modifier = Modifier.padding(start = 15.dp)
                    ) {
                        Text(
                            text = userState.name,
                            color = Color.White,
                        )
                        Row() {
                            Text(
                                text = "Welcome Back ",
                                color = Color.White,
                                fontSize = 12.sp,
                            )
                            Text("👋")
                        }
                    }

                    Button(
                        onClick = authViewModel::handleLogout
                    ) {
                        Text("Logout")
                    }
                }
            }
        }

        // Now Playing Movies
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Now Playing")

                Text(
                    text = "See all",
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable {
                            homeViewModel.onAllMoviesClick("now_playing")
                        }
                        .border(
                            width = 1.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }

            when {
                // Error
                nowPlayingState.error != null && nowPlayingState.movies.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Error: ${nowPlayingState.error}", color = MaterialTheme.colorScheme.error)

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { homeViewModel.fetchNowPlayingMovies() }) {
                            Text("Retry")
                        }
                    }
                }

                // Loading
                nowPlayingState.movies.isEmpty() -> {
                    NowPlayingSkeleton()
                }

                // Movie list
                else -> {
                    NowPlayingList(nowPlayingState.movies) {
                        homeViewModel.onMovieClick(it.id)
                    }
                }
            }
        }

        // Popular Movies
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Popular")

                Text(
                    text = "See all",
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable {
                            homeViewModel.onAllMoviesClick("popular")
                        }
                        .border(
                            width = 1.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }

            when {
                // Error
                popularState.error != null && popularState.movies.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Error: ${popularState.error}", color = MaterialTheme.colorScheme.error)

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { homeViewModel.fetchPopular() }) {
                            Text("Retry")
                        }
                    }
                }

                // Loading
                popularState.movies.isEmpty() -> {
                    PopularSkeleton()
                }

                // Movie list
                else -> {
                    PopularList(popularState.movies, genres) {
                        homeViewModel.onMovieClick(it.id)
                    }
                }
            }
        }
    }
}