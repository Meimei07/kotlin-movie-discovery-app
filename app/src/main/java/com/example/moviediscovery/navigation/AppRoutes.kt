package com.example.moviediscovery.navigation

import kotlinx.serialization.Serializable

interface AppRoutes {
    @Serializable
    object AuthGraph

    @Serializable
    object MainGraph

    @Serializable
    object Splash

    // Auth
    @Serializable
    object Register

    @Serializable
    object Login

    @Serializable
    object ForgetPassword

    @Serializable
    object VerifyOtp

    @Serializable
    object ResetPassword

    // Main
    @Serializable
    object Home

    @Serializable
    data class MovieDetails(val id: Int)

    @Serializable
    data class MovieReviews(val movieId: Int)

    @Serializable
    data class MovieCredits(val type: String, val movieId: Int)

    @Serializable
    data class AllMovies(val type: String)

    @Serializable
    object Search

    @Serializable
    object Favourite

    @Serializable
    object Profile
}