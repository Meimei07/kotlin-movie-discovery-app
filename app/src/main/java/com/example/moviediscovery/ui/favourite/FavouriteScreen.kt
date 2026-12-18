package com.example.moviediscovery.ui.favourite

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.moviediscovery.R
import com.example.moviediscovery.models.MovieDetailsModel
import com.example.moviediscovery.navigation.AppRoutes
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.home.formatDate
import kotlin.math.round

@Composable
fun FavouriteScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
) {
    val favouriteViewModel: FavouriteViewModel = viewModel()
    val favouriteMovieUiState by favouriteViewModel.favouriteMovieUiState.collectAsState()
    val allFavouriteMoviesUiState by favouriteViewModel.allFavouriteMoviesUiState.collectAsState()
    val allFavouriteMovies by favouriteViewModel.allFavourites.collectAsState()

    val userState by authViewModel.userInfoState.collectAsState()
    val context = LocalContext.current

    // Whenever user movieIds change, this will be triggered
    // So when successfully remove a favourite movie,
    // calling authViewModel.getUser() will fetch new user movieIds, which will trigger this
    LaunchedEffect(userState.movieIds) {
        favouriteViewModel.getAllFavouriteMovies(userState.movieIds)
    }

    LaunchedEffect(favouriteViewModel) {
        favouriteViewModel.event.collect { event ->
            when(event) {
                is FavouriteViewModel.UiEvent.NavigateToDetails -> {
                    navController.navigate(AppRoutes.MovieDetails(event.id))
                }
            }
        }
    }

    LaunchedEffect(favouriteMovieUiState) {
        when(val uiState = favouriteMovieUiState) {
            is FavouriteMovieUiState.Success -> {
                // Refetch user so userState.movieIds stays updated across all screens
                authViewModel.getUser()
                favouriteViewModel.resetFavouriteMovieUiState()

                // Use the instant response (uiState.isFavourite) from the API response for immediate Toast feedback
                Toast.makeText(
                    context,
                    if(uiState.isFavourite) "Added to favourite"
                    else "Removed from favourite",
                    Toast.LENGTH_SHORT
                ).show()
            }
            is FavouriteMovieUiState.Error -> {
                Toast.makeText(context, uiState.message, Toast.LENGTH_SHORT).show()
            }
            else -> return@LaunchedEffect
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(10.dp)) {
        when(val state = allFavouriteMoviesUiState) {
            is AllFavouriteMoviesUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is AllFavouriteMoviesUiState.Success -> {
                if(allFavouriteMovies.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.movie),
                            contentDescription = "icon",
                            tint = Color.Gray,
                            modifier = Modifier.padding(bottom = 15.dp).size(80.dp),
                        )
                        Text(
                            text = "No Favourite Movies",
                            fontSize = 18.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = "Browse movies and add them as your favourite",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
                else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 7.dp)
                    ) {
                        itemsIndexed(
                            items = allFavouriteMovies,
                            key = { index, movie -> "${movie.id}-$index" })
                        { index, movie ->
                            FavouriteItem(
                                movie,
                                onMovieClick = { favouriteViewModel.onMovieClick(movie.id) },
                                onFavouriteClick = { favouriteViewModel.addFavouriteMovie(movie.id) },
                            )
                        }
                    }
                }
            }

            is AllFavouriteMoviesUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(onClick = { favouriteViewModel.getAllFavouriteMovies(userState.movieIds) }) {
                        Text("Retry")
                    }
                }
            }

            else -> return
        }
    }


}

@Composable
fun FavouriteItem(
    movie: MovieDetailsModel,
    onMovieClick: () -> Unit,
    onFavouriteClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(150.dp)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onMovieClick,
            )
    ) {
        // Image - Favourite btn
        Box {
            AsyncImage(
                model = if(movie.backdropPath.isNullOrBlank() && movie.posterPath.isNullOrBlank())
                    R.drawable.no_image
                else "https://image.tmdb.org/t/p/w500${movie.posterPath ?: movie.backdropPath}",
                contentDescription = movie.title,
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
            Icon(
                painter = painterResource(R.drawable.favorite),
                contentDescription = "favorite icon",
                tint = Color.Red,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 3.dp, start = 3.dp)
                    .size(28.dp)
                    .clickable { onFavouriteClick() },
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = movie.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.Top
                ) {
                    Image(
                        painter = painterResource(R.drawable.star),
                        contentDescription = "star icon",
                        colorFilter = ColorFilter.tint(Color.Red),
                        modifier = Modifier.width(18.dp)
                    )
                    Text(
                        text = "${round(movie.rating)}/10 IMDb",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 5.dp)
                    )
                }
                FlowRow (
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    movie.genres.forEach { genre ->
                        Text(
                            text = genre.name,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .background(Color(0xFF4A4949), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp),
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Image(
                    painter = painterResource(R.drawable.calendar),
                    contentDescription = "calendar icon",
                    colorFilter = ColorFilter.tint(Color.Red),
                    modifier = Modifier.width(18.dp)
                )
                Text(
                    text = formatDate(movie.releasedDate ?: "Unknown date"),
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(start = 5.dp)
                )
            }
        }
    }
}