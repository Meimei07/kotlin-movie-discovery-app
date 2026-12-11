package com.example.moviediscovery.ui.credit

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.moviediscovery.R
import com.example.moviediscovery.models.CastModel
import com.example.moviediscovery.models.CrewModel

@Composable
fun AllCreditsScreen(type: String, movieId: Int?) {
    val context = LocalContext.current
    if(type.trim() == "") {
        Toast.makeText(context, "Something went wrong", Toast.LENGTH_SHORT).show();
        Log.e("Credit", "parameter 'type' is missing")
        return
    }

    if (movieId == null) {
        Toast.makeText(context, "Something went wrong", Toast.LENGTH_SHORT).show();
        Log.e("Credit", "movie id is null")
        return
    }

    val gridState = rememberLazyGridState()
    val viewModel: CreditViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()
    val credits = (state as? CreditUiState.Success)?.data
    val casts = credits?.cast.orEmpty()
    val crews = credits?.crew.orEmpty()

    // Fetch once per movie id, not on every recomposition
    LaunchedEffect(movieId) {
        viewModel.fetchCredits(movieId)
    }

    Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        when(val currentState = state) {
            is CreditUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is CreditUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = gridState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                ) {
                    when(type) {
                        "cast" -> items(casts) { CastItem(it) }
                        "crew" -> items(crews) { CrewItem(it) }
                    }
                }
            }

            is CreditUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: ${currentState.message}", color = MaterialTheme.colorScheme.error)

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(onClick = { viewModel.fetchCredits(movieId) }) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}

@Composable
fun CastItem(cast: CastModel, displayAll: Boolean = true) {
    Column(
        modifier = Modifier
            .padding(end = 7.dp)
            .then(if (displayAll) Modifier.wrapContentWidth() else Modifier.width(120.dp)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = if (displayAll) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        AsyncImage(
            model = if(cast.profilePath != null)
                "https://image.tmdb.org/t/p/original${cast.profilePath}"
            else R.drawable.profile,
            contentDescription = "Cast profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if(displayAll) 90.dp else 70.dp)
                .clip(CircleShape)
        )
        Text(
            text = cast.name,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )
        Text(
            text = cast.character,
            fontSize = 10.sp,
            color = Color.LightGray,
            lineHeight = 14.sp,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
fun CrewItem(crew: CrewModel, displayAll: Boolean = true) {
    Column(
        modifier = Modifier
            .padding(end = 10.dp)
            .then(if(displayAll) Modifier.wrapContentWidth() else Modifier.width(120.dp)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = if(displayAll) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        AsyncImage(
            model = if(crew.profilePath != null)
                "https://image.tmdb.org/t/p/original${crew.profilePath}"
            else R.drawable.profile,
            contentDescription = "Crew profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if(displayAll) 90.dp else 70.dp)
                .clip(CircleShape)
        )
        Text(
            text = crew.name,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )
        Text(
            text = crew.job,
            fontSize = 10.sp,
            color = Color.LightGray,
            lineHeight = 14.sp,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}