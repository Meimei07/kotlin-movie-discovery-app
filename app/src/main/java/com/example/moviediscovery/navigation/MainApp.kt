package com.example.moviediscovery.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.auth.ForgetPasswordScreen
import com.example.moviediscovery.ui.auth.LoginScreen
import com.example.moviediscovery.ui.auth.PasswordViewModel
import com.example.moviediscovery.ui.auth.RegisterScreen
import com.example.moviediscovery.ui.auth.ResetPasswordScreen
import com.example.moviediscovery.ui.auth.SplashScreen
import com.example.moviediscovery.ui.auth.VerifyOtpScreen
import com.example.moviediscovery.ui.credit.AllCreditsScreen
import com.example.moviediscovery.ui.favourite.FavouriteScreen
import com.example.moviediscovery.ui.home.AllMoviesScreen
import com.example.moviediscovery.ui.home.HomeScreen
import com.example.moviediscovery.ui.movieDetails.MovieDetailsScreen
import com.example.moviediscovery.ui.profile.ProfileScreen
import com.example.moviediscovery.ui.review.AllReviewsScreen
import com.example.moviediscovery.ui.search.SearchScreen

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
        startDestination = AppRoutes.Splash,
        modifier = modifier,
    ) {
        // Start at SplashScreen to check user auth status before routing to main or auth
        composable<AppRoutes.Splash> { SplashScreen(navController, authViewModel) }

        navigation<AppRoutes.AuthGraph>(
            startDestination = AppRoutes.Register
        ) {
            composable<AppRoutes.Register> { RegisterScreen(navController, authViewModel) }
            composable<AppRoutes.Login> { LoginScreen(navController, authViewModel) }
            composable<AppRoutes.ForgetPassword> { ForgetPasswordScreen(navController, passwordViewModel) }
            composable<AppRoutes.VerifyOtp> { VerifyOtpScreen(navController, passwordViewModel) }
            composable<AppRoutes.ResetPassword> { ResetPasswordScreen(navController, passwordViewModel) }
        }

        navigation<AppRoutes.MainGraph>(
            startDestination = AppRoutes.Home
        ) {
            composable<AppRoutes.Home> { HomeScreen(navController, authViewModel) }
            composable<AppRoutes.MovieDetails> { nav ->
                val movieDetails: AppRoutes.MovieDetails = nav.toRoute()
                MovieDetailsScreen(navController, movieDetails.id, authViewModel)
            }
            composable<AppRoutes.MovieReviews> { nav ->
                val movieReviews: AppRoutes.MovieReviews = nav.toRoute()
                AllReviewsScreen(movieReviews.movieId)
            }
            composable<AppRoutes.MovieCredits> { nav ->
                val movieCredits: AppRoutes.MovieCredits = nav.toRoute()
                AllCreditsScreen(movieCredits.type, movieCredits.movieId)
            }
            composable<AppRoutes.AllMovies> { nav ->
                val allMovies: AppRoutes.AllMovies = nav.toRoute()
                AllMoviesScreen(navController, allMovies.type)
            }

            composable<AppRoutes.Search> { SearchScreen(navController) }

            composable<AppRoutes.Favourite> { FavouriteScreen(navController, authViewModel) }

            composable<AppRoutes.Profile> { ProfileScreen(navController, authViewModel) }
        }

    }
}