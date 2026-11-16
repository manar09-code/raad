package com.raad.app.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// The API routes the app can call
interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @GET("api/restaurants")
    suspend fun restaurants(): List<Restaurant>

    @GET("api/restaurants/{id}")
    suspend fun restaurant(@Path("id") id: String): RestaurantDetail
}

object Api {
    // With the USB cable and "adb reverse", the phone reaches the API on the PC at localhost
    const val BASE_URL = "http://localhost:5000/"

    // Adds the login token to every request
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
            Session.token?.let { request.addHeader("Authorization", "Bearer $it") }
            chain.proceed(request.build())
        }
        .build()

    val service: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
