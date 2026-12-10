package com.example.moviediscovery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moviediscovery.ui.home.HomeScreen
import com.example.moviediscovery.ui.theme.MovieDiscoveryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController();

            MovieDiscoveryTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProvideTextStyle(value = LocalTextStyle.current.copy(color = Color.White)) {
                        MainApp(
                            navController,
                            modifier = Modifier
                                .padding(innerPadding)
                                .background(Color.Black)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainApp(navController: NavHostController, modifier: Modifier) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier,
    ) {
        composable(route = "home") { HomeScreen() }
    }
}