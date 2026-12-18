package com.example.moviediscovery.apiService

import com.example.moviediscovery.BuildConfig
import com.example.moviediscovery.models.LoginModel
import com.example.moviediscovery.models.RegisterModel
import com.example.moviediscovery.ui.auth.ForgetPasswordRequest
import com.example.moviediscovery.ui.auth.ResetPasswordRequest
import com.example.moviediscovery.ui.auth.VerifyOtpRequest
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
data class Response<T>(
    val success: Boolean,
    val message: String?,
    val data: T? = null,
)

data class TokenResponse(
    @SerializedName("access_token") val token: String?,
)

data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    @SerializedName("favourite_movie_ids") val movieIds: List<Int>,
)

interface AuthApiService {
    @POST("auth/register")
    suspend fun register(@Body payload: RegisterModel): Response<TokenResponse>

    @POST("auth/login")
    suspend fun login(@Body payload: LoginModel): Response<TokenResponse>

    @POST("auth/forget-password")
    suspend fun forgetPassword(@Body payload: ForgetPasswordRequest): Response<Nothing>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body payload: VerifyOtpRequest): Response<Nothing>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body payload: ResetPasswordRequest): Response<Nothing>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<Nothing>

    @GET("auth/me")
    suspend fun me(@Header("Authorization") token: String): Response<UserResponse>
}

val authRetrofit: Retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.API_BASE_URL)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val authApi: AuthApiService = authRetrofit.create(AuthApiService::class.java)