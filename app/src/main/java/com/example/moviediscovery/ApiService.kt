package com.example.moviediscovery

import com.example.moviediscovery.models.GenreModel
import com.example.moviediscovery.models.MovieModel
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class MovieResponse(val page: Int, @SerializedName("total_pages") val totalPages: Int, val results: List<MovieModel>)
data class GenreResponse(val genres: List<GenreModel>)

interface MovieApi {
    @GET("movie/now_playing")
    suspend fun getNowPlaying(
        @Query("page") page: Int,
        @Query("api_key") key: String
    ): MovieResponse

    @GET("movie/popular")
    suspend fun getPopular(
        @Query("page") page: Int,
        @Query("api_key") key: String
    ): MovieResponse

    @GET("genre/movie/list")
    suspend fun getGenres(@Query("api_key") key: String): GenreResponse
}

val retrofit = Retrofit.Builder()
    .baseUrl("https://api.themoviedb.org/3/")
    .addConverterFactory(GsonConverterFactory.create())
    .build();

val movieApi = retrofit.create(MovieApi::class.java);