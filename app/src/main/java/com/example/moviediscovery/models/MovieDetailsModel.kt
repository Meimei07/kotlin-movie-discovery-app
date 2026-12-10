package com.example.moviediscovery.models

import com.google.gson.annotations.SerializedName

data class MovieDetailsModel(
    val id: Int,
    val title: String,
    val overview: String?,
    val genres: List<GenreModel>,
    val casts: List<CastModel>?,
    val crews: List<CrewModel>?,
    val trailer: String?,
    val budget: Long?,
    val revenue: Long?,
    val reviews: List<ReviewModel>,
    @SerializedName("runtime") val duration: Int,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releasedDate: String?,
    @SerializedName("vote_average") val rating: Double,
)

data class CastModel(
    val id: Int,
    val name: String,
    val character: String,
    @SerializedName("profile_path") val profilePath: String?,
)

data class CrewModel(
    val id: Int,
    val name: String,
    val job: String,
    @SerializedName("profile_path") val profilePath: String?,
)

data class TrailerModel(
    val key: String,
    val type: String,
    val site: String,
    val official: Boolean,
)

data class ReviewModel(
    val id: String,
    val content: String,
    @SerializedName("author_details") val authorDetails: AuthorDetailsModel,
) {
    data class AuthorDetailsModel(
        val name: String?,
        val username: String,
        val rating: Double,
        @SerializedName("avatar_path") val avatarPath: String?,
    )
}