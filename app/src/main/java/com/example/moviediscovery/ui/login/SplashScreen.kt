package com.example.moviediscovery.ui.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.moviediscovery.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashScreen(
    navController: NavHostController,
    viewModel: LoginViewModel,
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        // Keep splash screen visible for 2 seconds before checking is user authenticated
        delay(2000.milliseconds)
        val success = viewModel.getUser()

        if(!success) Toast.makeText(context, "Unauthenticated or failed to get user", Toast.LENGTH_SHORT).show()

        // If is authenticated and successfully get auth user info, navigate to main
        // Else navigate to auth
        navController.navigate(if(success) "main" else "auth") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box {
        Image(
            painter = painterResource(R.drawable.login_poster),
            contentDescription = "Login background poster",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(2.dp),
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Time to Dive Into Stories",
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp,
                color = Color.White,
                modifier = Modifier
                    .width(350.dp)
                    .padding(bottom = 15.dp),
            )

            Text(
                text = "Let every movie takes you to another world.",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = Color.LightGray,
                lineHeight = 15.sp,
                modifier = Modifier.width(235.dp),
            )
        }
    }
}