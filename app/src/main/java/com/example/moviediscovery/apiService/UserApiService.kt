package com.example.moviediscovery.apiService

import com.example.moviediscovery.BuildConfig
import com.example.moviediscovery.ui.favourite.FavouriteMovieRequest
import com.example.moviediscovery.ui.profile.UpdateNameRequest
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

data class FavouriteMovieResponse(@SerializedName("is_favourite") val isFavourite: Boolean)

interface UserApiService {
    @POST("users/add-favourite-movie")
    suspend fun addFavouriteMovie(
        @Header("Authorization") token: String,
        @Body payload: FavouriteMovieRequest,
    ): Response<FavouriteMovieResponse>

    @PUT("users/")
    suspend fun updateUser(
        @Header("Authorization") token: String,
        @Body payload: UpdateNameRequest,
    ): Response<Nothing>

    @DELETE("users/")
    suspend fun deleteUser(@Header("Authorization") token: String): Response<Nothing>
}

val userRetrofit: Retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.API_BASE_URL)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val userApi: UserApiService = userRetrofit.create(UserApiService::class.java)