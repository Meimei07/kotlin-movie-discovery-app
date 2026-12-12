package com.example.moviediscovery.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import com.example.moviediscovery.R
import com.example.moviediscovery.models.MovieModel
import kotlin.math.round

@Composable
fun NowPlayingList(movies: List<MovieModel>, onMovieClick: (MovieModel) -> Unit) {
    LazyRow(modifier = Modifier.padding(horizontal = 7.dp)) {
        items(movies.take(10), key = { it.id }) { movie ->
            NowPlayingItem(movie, onMovieClick)
        }
    }
}

@Composable
fun NowPlayingItem(movie: MovieModel, onClick: (MovieModel) -> Unit) {
    Column (
        modifier = Modifier
            .width(150.dp)
            .wrapContentHeight()
            .padding(horizontal = 5.dp)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = { onClick(movie) }
            )
    ) {
        Column() {
            AsyncImage(
                model = if(movie.backdropPath.isNullOrEmpty() && movie.posterPath.isNullOrEmpty())
                    R.drawable.no_image
                    else "https://image.tmdb.org/t/p/w500${movie.posterPath ?: movie.backdropPath}",
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier = Modifier.padding(5.dp)
            ) {
                Text(
                    text = movie.title,
                    maxLines = 1,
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
                        color = Color.LightGray,
                        modifier = Modifier.padding(start = 5.dp)
                    )
                }
            }
        }
    }
}