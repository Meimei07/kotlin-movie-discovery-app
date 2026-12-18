package com.example.moviediscovery.apiService

import com.example.moviediscovery.BuildConfig
import com.example.moviediscovery.models.CastModel
import com.example.moviediscovery.models.CrewModel
import com.example.moviediscovery.models.GenreModel
import com.example.moviediscovery.models.MovieModel
import com.example.moviediscovery.models.ReviewModel
import com.example.moviediscovery.models.TrailerModel
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class MovieResponse(
    val page: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int,
    val results: List<MovieModel>
)
data class GenreResponse(val genres: List<GenreModel>)
data class MovieDetailsResponse(
    val id: Int,
    val title: String,
    val overview: String?,
    val genres: List<GenreModel>,
    val status: String?,
    val credits: CreditResponse?,
    val videos: Video?,
    val budget: Long?,
    val revenue: Long?,
    val reviews: ReviewResponse?,
    @SerializedName("runtime") val duration: Int?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releasedDate: String?,
    @SerializedName("vote_average") val rating: Double,
)
data class CreditResponse(val cast: List<CastModel>, val crew: List<CrewModel> )
data class Video (val results: List<TrailerModel>)
data class ReviewResponse(
    val page: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int,
    val results: List<ReviewModel>
)

interface MovieApi {
    @GET("movie/now_playing")
    suspend fun getNowPlaying(@Query("page") page: Int): MovieResponse

    @GET("movie/popular")
    suspend fun getPopular(@Query("page") page: Int): MovieResponse

    @GET("genre/movie/list")
    suspend fun getGenres(): GenreResponse

    @GET("movie/{id}?append_to_response=credits,crews,videos,reviews")
    suspend fun getMovieDetails(@Path("id") id: Int): MovieDetailsResponse

    @GET("movie/{id}")
    suspend fun getMovieById(@Path("id") id: Int): MovieDetailsResponse

    @GET("movie/{id}/reviews")
    suspend fun getReviews(
        @Path("id") id: Int,
        @Query("page") page: Int
    ): ReviewResponse

    @GET("movie/{id}/credits")
    suspend fun getCredits(@Path("id") id: Int): CreditResponse

    @GET("search/movie")
    suspend fun searchMovie(
        @Query("query") query: String,
        @Query("page") page: Int
    ): MovieResponse
}

// Automatically attaches the TMDB API key to every outgoing request
private val okHttpClient = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val originalRequest = chain.request()
        val newUrl = originalRequest.url.newBuilder()
            .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
            .build()

        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()

        chain.proceed(newRequest)
    }
    .build()

val movieRetrofit: Retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.TMDB_BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val movieApi: MovieApi = movieRetrofit.create(MovieApi::class.java)