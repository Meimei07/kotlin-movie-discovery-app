package com.example.moviediscovery

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.Path
interface UserApiService {
    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Path("id") id: String,
        @Header("Authorization") token: String
    ): Response<Nothing>
}

val userRetrofit: Retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.API_BASE_URL)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val userApi: UserApiService = userRetrofit.create(UserApiService::class.java)