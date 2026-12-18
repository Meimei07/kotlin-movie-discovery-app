package com.example.moviediscovery.models

import com.google.gson.annotations.SerializedName

data class MovieModel(
    val id: Int,
    val title: String,
    @SerializedName("genre_ids") val genreIds: List<Int>,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val rating: Double,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
)

data class GenreModel(
    val id: Int,
    val name: String,
)
