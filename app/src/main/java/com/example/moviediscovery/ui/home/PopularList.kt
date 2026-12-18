package com.example.moviediscovery.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.moviediscovery.R
import com.example.moviediscovery.models.MovieModel
import kotlin.math.round

@Composable
fun PopularList(
    movies: List<MovieModel>,
    onMovieClick: (MovieModel) -> Unit,
) {
    // Plain Column, not LazyColumn: because only render 5 items
    // This is placed inside HomeScreen's LazyColumn,
    // and a vertically scrolling list can't be nested in another one.
    Column(modifier = Modifier.padding(horizontal = 7.dp)) {
        movies.take(5).forEach { movie ->
            key(movie.id) {
                PopularItem(movie, onMovieClick)
            }
        }
    }
}

@Composable
fun PopularItem(movie: MovieModel, onClick: (MovieModel) -> Unit) {
    val homeViewModel: HomeViewModel = viewModel()
    val genreState by homeViewModel.genreUiState.collectAsState()
    val genres = (genreState as? GenreUiState.Success)?.data?.genres.orEmpty()

    Row(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .fillMaxWidth()
            .height(150.dp)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = { onClick(movie) }
            )
    ) {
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
                    movie.genreIds.mapNotNull { genreId -> genres.find { it.id == genreId } }
                        .forEach { genre ->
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
                    text = formatDate(movie.releaseDate ?: "Unknown date"),
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(start = 5.dp)
                )
            }
        }
    }
}