package com.example.moviediscovery.ui.review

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.moviediscovery.R
import kotlin.math.round

@Composable
fun AllReviewsScreen(movieId: Int?) {
    val context = LocalContext.current
    if (movieId == null) {
        Toast.makeText(context, "Something went wrong", Toast.LENGTH_SHORT).show();
        return
    }

    val viewModel: ReviewViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()
    val reviews   = state.reviews
    val isLoading = state.isLoading
    val listState = rememberLazyListState()

    // Fetch once per movie id, not on every recomposition
    LaunchedEffect(movieId) {
        viewModel.fetchReviews(movieId)
    }

    // Infinite scroll: watch the last visible item while scrolling,
    // and load the next page when it's near the end of the list.
    // Restarts when reviews.size changes so it checks against the new size.
    LaunchedEffect(listState, reviews.size) {
        // Turn the list's scroll state into a Flow that emits on every change
        snapshotFlow {
            // Index of the last item currently visible on screen (null if list is empty)
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisibleIndex -> // Runs each time that index changes
            // User is within the last 3 items -> time to load more
            if (lastVisibleIndex != null && lastVisibleIndex >= reviews.size - 3) {
                viewModel.fetchReviews(movieId) // Fetch next page (viewModel ignores it if already loading / no more pages)
            }
        }
    }

    ProvideTextStyle(value = LocalTextStyle.current.copy(fontSize = 14.sp, color = Color.White)) {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp),
            ) {
                items(reviews, key = { it.id }) { review ->
                    Column() {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = if (review.authorDetails.avatarPath != null)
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
                                        text = if (review.authorDetails.name != "") (review.authorDetails.name
                                            ?: "Unknown") else "Unknown",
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

                        FlowRow(
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(5.dp))
                                .padding(10.dp),
                        ) {
                            var expanded by remember { mutableStateOf(false) }

                            Text(
                                text = review.content,
                                fontSize = 12.sp,
                                maxLines = if (expanded) Int.MAX_VALUE else 3,
                            )

                            if (!expanded) {
                                Text(
                                    text = "See more...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.LightGray,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .clickable {
                                            expanded = true
                                        }
                                        .fillMaxWidth(),
                                )
                            } else {
                                Text(
                                    text = "See less",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.LightGray,
                                    textDecoration = TextDecoration.Underline,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .clickable {
                                            expanded = false
                                        }
                                        .fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                if (isLoading && reviews.isNotEmpty()) {
                    item {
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

            // First load: centered on the whole screen, drawn on top of the list
            if (isLoading && reviews.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}