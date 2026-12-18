package com.example.moviediscovery.models

import com.google.gson.annotations.SerializedName

data class MovieDetailsModel(
    val id: Int,
    val title: String,
    val overview: String? = null,
    val genres: List<GenreModel>,
    val casts: List<CastModel> = emptyList(),
    val crews: List<CrewModel> = emptyList(),
    val trailer: String? = null,
    val budget: Long? = null,
    val revenue: Long? = null,
    val reviews: List<ReviewModel> = emptyList(),
    @SerializedName("runtime") val duration: Int? = 0,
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
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("author_details") val authorDetails: AuthorDetailsModel,
) {
    data class AuthorDetailsModel(
        val name: String?,
        val username: String,
        val rating: Double,
        @SerializedName("avatar_path") val avatarPath: String?,
    )
}