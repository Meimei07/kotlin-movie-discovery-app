package com.example.moviediscovery.ui.movieDetails

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.moviediscovery.R
import com.example.moviediscovery.navigation.AppRoutes
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.credit.CastItem
import com.example.moviediscovery.ui.credit.CrewItem
import com.example.moviediscovery.ui.favourite.FavouriteMovieUiState
import com.example.moviediscovery.ui.favourite.FavouriteViewModel
import kotlin.math.round

@Composable
fun MovieDetailsScreen(
    navController: NavHostController,
    movieId: Int?,
    authViewModel: AuthViewModel,
) {
    val context = LocalContext.current
    if(movieId == null) {
        Toast.makeText(context, "Something went wrong", Toast.LENGTH_SHORT).show();
        return
    }

    val movieDetailsViewModel: MovieDetailsViewModel = viewModel()
    val uriHandler = LocalUriHandler.current
    val uiState by movieDetailsViewModel.uiState.collectAsState()
    val movie = (uiState as? MovieDetailsUiState.Success)?.data
    var activeTab by remember { mutableStateOf("storyline") }

    val favouriteViewModel: FavouriteViewModel = viewModel()
    val favouriteMovieUiState by favouriteViewModel.favouriteMovieUiState.collectAsState()
    val isFavourite = authViewModel.userInfoState.collectAsState().value.movieIds.contains(movieId)

    // Fetch once per movie id, not on every recomposition
    LaunchedEffect(movieId) {
        movieDetailsViewModel.fetchMovieDetails(movieId)
    }

    LaunchedEffect(movieDetailsViewModel) {
        movieDetailsViewModel.event.collect { event ->
            when(event) {
                is MovieDetailsViewModel.UiEvent.NavigateToAllReviews -> {
                    navController.navigate(AppRoutes.MovieReviews(event.movieId))
                }
                is MovieDetailsViewModel.UiEvent.NavigateToAllCasts -> {
                    navController.navigate(AppRoutes.MovieCredits("cast", event.movieId))
                }
                is MovieDetailsViewModel.UiEvent.NavigateToAllCrews -> {
                    navController.navigate(AppRoutes.MovieCredits("crew", event.movieId))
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

    when(val state = uiState) {
        is MovieDetailsUiState.Loading -> {
            MovieDetailsSkeleton(navController)
        }

        is MovieDetailsUiState.Success -> {
            ProvideTextStyle(value = LocalTextStyle.current.copy(fontSize = 14.sp)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 50.dp),
                ) {
                    // Backdrop image - Title - Genres - Back btn
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Backdrop image
                        AsyncImage(
                            model = if(movie?.backdropPath.isNullOrBlank()  && movie?.posterPath.isNullOrBlank())
                                R.drawable.no_image
                            else "https://image.tmdb.org/t/p/original${movie.backdropPath ?: movie.posterPath}",
                            contentDescription = movie?.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                        )

                        // Black fade at the top (status bar, back button) and the bottom (title, genres)
                        // so the white content stays readable
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = 0.5f),
                                        0.25f to Color.Transparent,
                                        0.5f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.5f),
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // Title
                            Text(
                                text = movie?.title ?: "...",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 30.sp,
                            )

                            // Genres
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                itemVerticalAlignment = Alignment.CenterVertically,
                            ) {
                                movie?.genres?.forEachIndexed { index, genre ->
                                    if (genre.name == "") return@forEachIndexed
                                    Text(
                                        text = genre.name,
                                        fontSize = 11.sp,
                                    )

                                    if (index == movie.genres.size - 1) return@forEachIndexed
                                    Image(
                                        painter = painterResource(R.drawable.circle),
                                        contentDescription = "circle icon",
                                        colorFilter = ColorFilter.tint(Color.Red),
                                        modifier = Modifier.size(5.dp),
                                    )
                                }
                            }
                        }

                        // Back btn
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 50.dp, start = 15.dp, end = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrow_left),
                                contentDescription = "arrow left icon",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clickable {
                                        navController.popBackStack()
                                    },
                            )
                            Icon(
                                painter = painterResource(R.drawable.favorite),
                                contentDescription = "favorite icon",
                                tint = if(isFavourite) Color.Red else Color.White,
                                modifier = Modifier
                                    .size(35.dp)
                                    .clickable {
                                        favouriteViewModel.addFavouriteMovie(movieId)
                                    },
                            )
                        }
                    }

                    // Trailer btn - Rating - Duration
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        // Trailer btn
                        Row(
                            modifier = Modifier
                                .border(1.dp, Color.Red, RoundedCornerShape(10.dp))
                                .background(Color.Red.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                .clickable {
                                    uriHandler.openUri("https://youtu.be/${movie?.trailer}")
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        {
                            Image(
                                painter = painterResource(R.drawable.play_arrow),
                                contentDescription = "play icon",
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp),
                                colorFilter = ColorFilter.tint(Color.White),
                            )
                            Text(
                                text = "Trailer",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 5.dp),
                            )
                        }

                        // Rating
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 6.dp),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.star),
                                contentDescription = "star icon",
                                modifier = Modifier
                                    .size(20.dp)
                                    .offset(y = (-5.dp)),
                                colorFilter = ColorFilter.tint(Color.Red),
                            )
                            Column(modifier = Modifier.padding(start = 5.dp)) {
                                Text(text = "IMDB Rating")
                                Text(
                                    text = "${round(movie?.rating ?: 0.0)}/10 IMDb",
                                    color = Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.offset(y = (-3.dp)),
                                )
                            }
                        }

                        // Duration
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.clock),
                                contentDescription = "clock icon",
                                modifier = Modifier
                                    .size(20.dp)
                                    .offset(y = (-5.dp)),
                                colorFilter = ColorFilter.tint(Color.Red),
                            )
                            Column(modifier = Modifier.padding(start = 5.dp)) {
                                Text(text = "Duration")
                                Text(
                                    text = formatDuration(movie?.duration ?: 0),
                                    color = Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.offset(y = (-3.dp)),
                                )
                            }
                        }
                    }

                    // Overview
                    Column(modifier = Modifier.padding(15.dp)) {
                        Column(modifier = Modifier.padding(bottom = 5.dp),) {
                            Text(
                                text = "About ${movie?.title ?: "..."}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.35f)
                                    .height(3.dp)
                                    .background(Color.Red, RoundedCornerShape(15.dp))
                            )
                        }

                        Column(modifier = Modifier.padding(vertical = 15.dp)) {
                            // Released date
                            Row() {
                                Text(
                                    text = "Released date:",
                                    color = Color.LightGray,
                                    modifier = Modifier.padding(end = 25.dp),
                                )
                                Text(text = movie?.releasedDate ?: "Not specified")
                            }

                            // Producer
                            Row() {
                                Text(
                                    text = "Producer:",
                                    color = Color.LightGray,
                                    modifier = Modifier.padding(end = 60.dp),
                                )
                                val producers = movie?.crews?.filter { crew -> crew.job.contains("Producer") }

                                if((producers?.size ?: 0) > 0) {
                                    FlowRow() {
                                        producers?.take(3)?.forEachIndexed { index, producer ->
                                            Text(text = producer.name,)

                                            if (index == producers.size - 1) return@forEachIndexed
                                            Text(text = ", ")
                                        }
                                    }
                                } else {
                                    Text(text = "Not specified")
                                }
                            }

                            // Budget
                            Row() {
                                Text(
                                    text = "Budget:",
                                    color = Color.LightGray,
                                    modifier = Modifier.padding(end = 73.dp),
                                )
                                if(movie?.budget == null) {
                                    Text(text = "Not specified")
                                } else {
                                    Text(text = "${(movie.budget) / 1000000} million USD")
                                }
                            }

                            // Revenue
                            Row() {
                                Text(
                                    text = "Revenue:",
                                    color = Color.LightGray,
                                    modifier = Modifier.padding(end = 64.dp),
                                )
                                if(movie?.revenue == null) {
                                    Text(text = "Not specified")
                                } else {
                                    Text(text = "${(movie.revenue) / 1000000} million USD")
                                }
                            }
                        }
                    }

                    // Tabs: storyline - cast - crew - review
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 15.dp, end = 15.dp, bottom = 10.dp),
                        horizontalArrangement =  Arrangement.spacedBy(8.dp),
                    ) {
                        // Storyline
                        item {
                            Text(
                                text = "Storyline",
                                fontSize = 15.sp,
                                color = if(activeTab == "storyline") Color.Black else Color.White,
                                modifier = Modifier
                                    .clickable {
                                        activeTab = "storyline"
                                    }
                                    .border(
                                        width = 1.dp,
                                        color = Color.Gray,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .background(
                                        if (activeTab == "storyline") Color.White else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                            )
                        }

                        // Cast
                        item {
                            Text(
                                text = "Cast",
                                fontSize = 15.sp,
                                color = if(activeTab == "cast") Color.Black else Color.White,
                                modifier = Modifier
                                    .clickable {
                                        activeTab = "cast"
                                    }
                                    .border(
                                        width = 1.dp,
                                        color = Color.Gray,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .background(
                                        if (activeTab == "cast") Color.White else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                            )
                        }

                        // Crew
                        item {
                            Text(
                                text = "Crew",
                                fontSize = 15.sp,
                                color = if(activeTab == "crew") Color.Black else Color.White,
                                modifier = Modifier
                                    .clickable {
                                        activeTab = "crew"
                                    }
                                    .border(
                                        width = 1.dp,
                                        color = Color.Gray,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .background(
                                        if (activeTab == "crew") Color.White else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                            )
                        }

                        // Review
                        item {
                            Text(
                                text = "Review",
                                fontSize = 15.sp,
                                color = if(activeTab == "review") Color.Black else Color.White,
                                modifier = Modifier
                                    .clickable {
                                        activeTab = "review"
                                    }
                                    .border(
                                        width = 1.dp,
                                        color = Color.Gray,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .background(
                                        if (activeTab == "review") Color.White else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                            )
                        }
                    }

                    when(activeTab) {
                        "storyline" -> {
                            Column(modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 15.dp)) {
                                Text(
                                    text = "Storyline",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.35f)
                                        .height(3.dp)
                                        .background(Color.Red, RoundedCornerShape(15.dp))
                                )
                            }
                            Text(
                                text = movie?.overview ?: "No overview",
                                modifier = Modifier.padding(15.dp),
                            )
                        }

                        "cast" -> {
                            Column(modifier = Modifier.padding(15.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                        Text(
                                            text = "Cast",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(bottom = 4.dp),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.35f)
                                                .height(3.dp)
                                                .background(Color.Red, RoundedCornerShape(15.dp))
                                        )
                                    }

                                    if((movie?.casts?.size ?: 0) > 10) {
                                        Row(
                                            modifier = Modifier.padding(bottom = 15.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "See all casts",
                                                fontSize = 12.sp,
                                                modifier = Modifier.clickable {
                                                    movie?.id?.let { id -> movieDetailsViewModel.onAllCastsClick(id) }
                                                }
                                            )
                                            Icon(
                                                painter = painterResource(R.drawable.arrow_forward),
                                                contentDescription = "arrow forward",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .padding(start = 5.dp)
                                                    .size(14.dp),
                                            )
                                        }
                                    }
                                }

                                if(movie?.casts?.size == 0) {
                                    Text(
                                        text = "No casts",
                                        modifier = Modifier.padding(bottom = 15.dp),
                                    )
                                } else {
                                    LazyRow() {
                                        items((movie?.casts ?: emptyList()).take(10), key = { it.id }) {
                                            CastItem(it, false)
                                        }
                                    }
                                }
                            }
                        }

                        "crew" -> {
                            Column(modifier = Modifier.padding(15.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                        Text(
                                            text = "Crew",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(bottom = 4.dp),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.35f)
                                                .height(3.dp)
                                                .background(Color.Red, RoundedCornerShape(15.dp))
                                        )
                                    }

                                    if((movie?.crews?.size ?: 0) > 10) {
                                        Row(
                                            modifier = Modifier.padding(bottom = 15.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "See all crews",
                                                fontSize = 12.sp,
                                                modifier = Modifier.clickable {
                                                    movie?.id?.let { id -> movieDetailsViewModel.onAllCrewsClick(id) }
                                                }
                                            )
                                            Icon(
                                                painter = painterResource(R.drawable.arrow_forward),
                                                contentDescription = "arrow forward",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .padding(start = 5.dp)
                                                    .size(14.dp),
                                            )
                                        }
                                    }
                                }

                                if(movie?.crews?.size == 0) {
                                    Text(
                                        text = "No crews",
                                        modifier = Modifier.padding(bottom = 15.dp),
                                    )
                                } else {
                                    LazyRow() {
                                        itemsIndexed((movie?.crews ?: emptyList()).take(10), key = { index, crew -> "${crew.id}_$index" }) { index, crew ->
                                            CrewItem(crew, false)
                                        }
                                    }
                                }
                            }
                        }

                        "review" -> {
                            Column(modifier = Modifier.padding(15.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                        Text(
                                            text = "Review",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(bottom = 4.dp),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.35f)
                                                .height(3.dp)
                                                .background(Color.Red, RoundedCornerShape(15.dp))
                                        )
                                    }

                                    if((movie?.reviews?.size ?: 0) > 5) {
                                        Row(
                                            modifier = Modifier.padding(bottom = 15.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "See all reviews",
                                                fontSize = 12.sp,
                                                modifier = Modifier.clickable {
                                                    movie?.id?.let { id -> movieDetailsViewModel.onAllReviewsClick(id) }
                                                }
                                            )
                                            Icon(
                                                painter = painterResource(R.drawable.arrow_forward),
                                                contentDescription = "arrow forward",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .padding(start = 5.dp)
                                                    .size(14.dp),
                                            )
                                        }
                                    }
                                }

                                if(movie?.reviews?.size == 0) {
                                    Text(
                                        text = "No reviews",
                                        modifier = Modifier.padding(bottom = 15.dp),
                                    )
                                } else {
                                    Column() {
                                        (movie?.reviews)?.take(5)?.forEach { review ->
                                            Column() {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(0.75f),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        AsyncImage(
                                                            model = if(review.authorDetails.avatarPath != null)
                                                                "https://image.tmdb.org/t/p/original${review.authorDetails.avatarPath}"
                                                            else R.drawable.profile,
                                                            contentDescription = "Review author profile",
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .clip(CircleShape),
                                                        )
                                                        Column(
                                                            verticalArrangement = Arrangement.Center,
                                                            modifier = Modifier.padding(start = 10.dp),
                                                        ) {
                                                            Text(
                                                                text = if(review.authorDetails.name != "") (review.authorDetails.name ?: "Unknown") else "Unknown",
                                                                modifier = Modifier.offset(y = 3.dp),
                                                            )
                                                            Text(
                                                                text = "@${review.authorDetails.username}",
                                                                color = Color.Gray,
                                                                fontSize = 11.sp,
                                                                modifier = Modifier.offset(y = (-5).dp),
                                                            )
                                                        }
                                                    }

                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(vertical = 6.dp),
                                                    ) {
                                                        Image(
                                                            painter = painterResource(R.drawable.star),
                                                            contentDescription = "star icon",
                                                            modifier = Modifier.size(20.dp),
                                                            colorFilter = ColorFilter.tint(Color.Red),
                                                        )
                                                        Text(
                                                            text = "${round(review.authorDetails.rating)}/10",
                                                            color = Color.Red,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(start = 7.dp),
                                                        )
                                                    }
                                                }

                                                Column(
                                                    modifier = Modifier
                                                        .padding(vertical = 10.dp)
                                                        .fillMaxWidth()
                                                        .border(1.dp, Color.DarkGray, RoundedCornerShape(5.dp))
                                                        .padding(10.dp),
                                                ) {
                                                    var expanded by remember { mutableStateOf(false) }
                                                    // True when the review is longer than 3 lines
                                                    var isLong by remember { mutableStateOf(false) }

                                                    Text(
                                                        text = review.content,
                                                        fontSize = 12.sp,
                                                        maxLines = if(expanded) Int.MAX_VALUE else 3,
                                                        onTextLayout = { result ->
                                                            if(!expanded) isLong = result.hasVisualOverflow
                                                        },
                                                    )

                                                    // Short reviews get no toggle
                                                    if(isLong && !expanded) {
                                                        Text(
                                                            text = "See more...",
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.LightGray,
                                                            textAlign = TextAlign.End,
                                                            modifier = Modifier.clickable {
                                                                expanded = true
                                                            }.fillMaxWidth(),
                                                        )
                                                    } else if(isLong) {
                                                        Text(
                                                            text = "See less",
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.LightGray,
                                                            textDecoration = TextDecoration.Underline,
                                                            textAlign = TextAlign.End,
                                                            modifier = Modifier.clickable {
                                                                expanded = false
                                                            }.fillMaxWidth(),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        is MovieDetailsUiState.Error -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)

                Spacer(modifier = Modifier.height(8.dp))

                Button(onClick = { movieDetailsViewModel.fetchMovieDetails(movieId) }) {
                    Text("Retry")
                }
            }
        }
    }
}

fun formatDuration(duration: Int): String {
    if(duration == 0) return "0h";

    val hours: Int = duration / 60;
    val minutes: Int = duration % 60;

    return "${hours.toString()}h ${minutes.toString()}m";
}