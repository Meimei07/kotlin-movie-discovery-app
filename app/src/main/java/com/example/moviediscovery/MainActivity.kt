package com.example.moviediscovery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.auth.ForgetPasswordScreen
import com.example.moviediscovery.ui.credit.AllCreditsScreen
import com.example.moviediscovery.ui.credit.CreditUiState
import com.example.moviediscovery.ui.credit.CreditViewModel
import com.example.moviediscovery.ui.home.AllMoviesScreen
import com.example.moviediscovery.ui.home.HomeScreen
import com.example.moviediscovery.ui.auth.LoginScreen
import com.example.moviediscovery.ui.auth.PasswordViewModel
import com.example.moviediscovery.ui.auth.SplashScreen
import com.example.moviediscovery.ui.movieDetails.MovieDetailsScreen
import com.example.moviediscovery.ui.auth.RegisterScreen
import com.example.moviediscovery.ui.auth.ResetPasswordScreen
import com.example.moviediscovery.ui.auth.VerifyOtpScreen
import com.example.moviediscovery.ui.favourite.FavouriteScreen
import com.example.moviediscovery.ui.profile.ProfileScreen
import com.example.moviediscovery.ui.review.AllReviewsScreen
import com.example.moviediscovery.ui.review.ReviewViewModel
import com.example.moviediscovery.ui.search.SearchScreen
import com.example.moviediscovery.ui.theme.MovieDiscoveryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()

            MovieDiscoveryTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        TopBar(navController)
                    },
                    bottomBar = {
                      BottomBar(navController)
                    },
                ) { innerPadding ->
                    ProvideTextStyle(value = LocalTextStyle.current.copy(color = Color.White)) {
                        MainApp(
                            navController,
                            modifier = Modifier
                                .padding(innerPadding)
                                .background(Color.Black),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainApp(navController: NavHostController, modifier: Modifier) {
    // Shared AuthViewModel to SplashScreen, RegisterScreen, LoginScreen, HomeScreen, and ProfileScreen
    // so that it reuses the same user & auth state
    val authViewModel: AuthViewModel = viewModel()

    // Shared PasswordViewModel to ForgetPasswordScreen, VerifyOtpScreen, and ResetPasswordScreen
    // so that it reuses the same email & otp state across the reset flow
    val passwordViewModel: PasswordViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = modifier,
    ) {
        // Start at SplashScreen to check user auth status before routing to main or auth
        composable(route = "splash") { SplashScreen(navController, authViewModel) }

        navigation(
            startDestination = "register",
            route = "auth",
        ) {
            composable(route = "register") { RegisterScreen(navController, authViewModel) }
            composable(route = "login") { LoginScreen(navController, authViewModel) }
            composable(route = "forget-password") { ForgetPasswordScreen(navController, passwordViewModel) }
            composable(route = "verify-otp") { VerifyOtpScreen(navController, passwordViewModel) }
            composable(route = "reset-password") { ResetPasswordScreen(navController, passwordViewModel) }
        }

        navigation(
            startDestination = "home",
            route = "main",
        ) {
            composable(route = "home") { HomeScreen(navController, authViewModel) }
            composable(
                route = "movie-details/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id")
                MovieDetailsScreen(navController, id, authViewModel)
            }
            composable(
                route = "reviews/{movie_id}",
                arguments = listOf(navArgument("movie_id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("movie_id")
                AllReviewsScreen(id)
            }
            composable(
                route = "credits/{type}/{movie_id}",
                arguments = listOf(
                    navArgument("type")     { type = NavType.StringType },
                    navArgument("movie_id") { type = NavType.IntType },
                ),
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: "cast"
                val id   = backStackEntry.arguments?.getInt("movie_id")
                AllCreditsScreen(type, id)
            }
            composable(
                route = "all-movies/{type}",
                arguments = listOf(
                    navArgument("type")     { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: ""
                AllMoviesScreen(navController, type)
            }

            composable(route = "search") { SearchScreen(navController) }

            composable(route = "favourite") { FavouriteScreen(navController, authViewModel) }

            composable(route = "profile") { ProfileScreen(navController, authViewModel) }
        }

    }
}

@Composable
fun TopBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val routes = listOf(
        "reviews/{movie_id}",
        "credits/{type}/{movie_id}",
        "all-movies/{type}",
        "favourite",
    )

    if(!routes.contains(currentRoute)) return

    val entry = navController.currentBackStackEntryAsState().value ?: return
    val label: (String, Int) -> String = { title, count ->
        if(count > 0) "$title ($count)"
        else title
    }

    val title = when (entry.destination.route) {
        "reviews/{movie_id}" -> {
            val count = viewModel<ReviewViewModel>(entry)
                .uiState
                .collectAsState()
                .value
                .count
            label("All reviews", count)
        }
        "credits/{type}/{movie_id}" -> {
            val credit = (viewModel<CreditViewModel>(entry)
                .uiState
                .collectAsState()
                .value as? CreditUiState.Success)
                ?.data

            if (navBackStackEntry?.arguments?.getString("type") == "crew") {
                val count = credit?.crew?.size ?: 0
                label("All crews", count)
            } else {
                val count = credit?.cast?.size ?: 0
                label("All casts", count)
            }
        }
        "all-movies/{type}" -> {
            if (navBackStackEntry?.arguments?.getString("type") == "now_playing") {
                "All now playing movies"
            } else {
                "All popular movies"
            }
        }
        "favourite" -> {
            val authViewModel: AuthViewModel = viewModel()
            val count = authViewModel.userInfoState.collectAsState().value.movieIds.size

            label("Favourite movies", count)
        }
        else -> return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .statusBarsPadding()
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.arrow_left),
            contentDescription = "Back",
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable { navController.popBackStack() },
        )
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 15.dp),
        )
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val routes = listOf(
        "home",
        "search",
        "favourite",
        "profile",
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    if (currentRoute == null || !routes.contains(currentRoute)) return

    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White,
        tonalElevation = 0.dp,
    ) {
        routes.forEach { route ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(
                            when (route) {
                                "home" -> R.drawable.home
                                "search" -> R.drawable.search
                                "favourite" -> R.drawable.favorite
                                "profile" -> R.drawable.person
                                else -> R.drawable.home
                            }
                        ),
                        contentDescription = route
                    )
                },
                label = {
                    Text(
                        when (route) {
                            "home" -> "Home"
                            "search" -> "Search"
                            "favourite" -> "Favourite"
                            "profile" -> "Profile"
                            else -> "Home"
                        },
                        fontWeight = if(currentRoute == route) FontWeight.Bold else FontWeight.Normal,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Red,
                    selectedTextColor = Color.White,
                    indicatorColor = Color(0xFF333333), // Pill background behind selected icon
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}