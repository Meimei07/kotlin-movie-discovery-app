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
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.moviediscovery.navigation.AppRoutes
import com.example.moviediscovery.navigation.MainApp
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.credit.CreditUiState
import com.example.moviediscovery.ui.credit.CreditViewModel
import com.example.moviediscovery.ui.review.ReviewViewModel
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
fun TopBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination ?: return
    val entry = navBackStackEntry ?: return

    val label: (String, Int) -> String = { title, count ->
        if (count > 0) "$title ($count)"
        else title
    }

    val title = when {
        destination.hasRoute<AppRoutes.MovieReviews>() -> {
            val count = viewModel<ReviewViewModel>(entry)
                .uiState
                .collectAsState()
                .value
                .count
            label("All reviews", count)
        }
        destination.hasRoute<AppRoutes.MovieCredits>() -> {
            val movieCredits = entry.toRoute<AppRoutes.MovieCredits>()
            val credit = (viewModel<CreditViewModel>(entry)
                .uiState
                .collectAsState()
                .value as? CreditUiState.Success)
                ?.data

            if (movieCredits.type == "crew") {
                val count = credit?.crew?.size ?: 0
                label("All crews", count)
            } else {
                val count = credit?.cast?.size ?: 0
                label("All casts", count)
            }
        }
        destination.hasRoute<AppRoutes.AllMovies>() -> {
            val allMovies = entry.toRoute<AppRoutes.AllMovies>()
            if (allMovies.type == "now_playing") {
                "All now playing movies"
            } else {
                "All popular movies"
            }
        }
        destination.hasRoute<AppRoutes.Favourite>() -> {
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

// Helper data class representing a single item in the bottom navigation bar
data class BottomNavItem(
    val route: Any,
    val iconRes: Int,
    val label: String
)

@Composable
fun BottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination ?: return

    val items = listOf(
        BottomNavItem(AppRoutes.Home, R.drawable.home, "Home"),
        BottomNavItem(AppRoutes.Search, R.drawable.search, "Search"),
        BottomNavItem(AppRoutes.Favourite, R.drawable.favorite, "Favourite"),
        BottomNavItem(AppRoutes.Profile, R.drawable.person, "Profile"),
    )

    // Hide the bottom bar if the current destination is not one of the main tab screens
    if (items.none { destination.hasRoute(it.route::class) }) return

    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White,
        tonalElevation = 0.dp,
    ) {
        items.forEach { item ->
            // Check if this item's route class matches the current destination class, to highlight it
            val isSelected = destination.hasRoute(item.route::class)
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        item.label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Red,
                    selectedTextColor = Color.White,
                    indicatorColor = Color(0xFF333333),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}