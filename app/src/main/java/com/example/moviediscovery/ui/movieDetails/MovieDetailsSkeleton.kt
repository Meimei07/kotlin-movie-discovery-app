package com.example.moviediscovery.ui.movieDetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.moviediscovery.R

@Composable
fun MovieDetailsSkeleton(navController: NavHostController) {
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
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
                        text = "...",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 30.sp,
                    )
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
                        tint = Color.White,
                        modifier = Modifier.size(35.dp),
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
                            text = "—/10 IMDb",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.offset(y = (-3).dp),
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
                            .offset(y = (-5).dp),
                        colorFilter = ColorFilter.tint(Color.Red),
                    )
                    Column(modifier = Modifier.padding(start = 5.dp)) {
                        Text(text = "Duration")
                        Text(
                            text = "—",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.offset(y = (-3).dp),
                        )
                    }
                }
            }

            // Overview
            Column(modifier = Modifier.padding(15.dp)) {
                Column(modifier = Modifier.padding(bottom = 5.dp),) {
                    Text(
                        text = "About ...",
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
                    }

                    // Producer
                    Row() {
                        Text(
                            text = "Producer:",
                            color = Color.LightGray,
                            modifier = Modifier.padding(end = 60.dp),
                        )
                    }

                    // Budget
                    Row() {
                        Text(
                            text = "Budget:",
                            color = Color.LightGray,
                            modifier = Modifier.padding(end = 73.dp),
                        )
                    }

                    // Revenue
                    Row() {
                        Text(
                            text = "Revenue:",
                            color = Color.LightGray,
                            modifier = Modifier.padding(end = 64.dp),
                        )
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
                        color = Color.Black,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = Color.Gray,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(
                                Color.White,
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
                        color = Color.White,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = Color.Gray,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(
                                Color.Transparent,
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
                        color = Color.White,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = Color.Gray,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(
                                Color.Transparent,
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
                        color = Color.White,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = Color.Gray,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(
                                Color.Transparent,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            }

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
        }
    }
}