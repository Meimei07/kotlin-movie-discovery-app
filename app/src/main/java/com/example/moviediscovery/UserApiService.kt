package com.example.moviediscovery

import com.example.moviediscovery.ui.profile.UpdateNameRequest
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.PUT

interface UserApiService {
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