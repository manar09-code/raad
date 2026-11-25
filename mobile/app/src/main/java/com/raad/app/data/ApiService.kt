// The link between the phone and the API. Retrofit turns each function below into an HTTP request:
// the annotation gives the method and the path (@GET, @POST...), @Body is the JSON sent, and the return
// type is the JSON received. "suspend" means the call runs in the background without freezing the screen.
// The same routes are described in docs/api.md and implemented in backend/src/routes.
package com.raad.app.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// The API routes the app can call
// All the routes the app can call
interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @PATCH("api/auth/me")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): UserResponse

    @GET("api/restaurants")
    suspend fun restaurants(): List<Restaurant>

    @GET("api/restaurants/{id}")
    suspend fun restaurant(@Path("id") id: String): RestaurantDetail

    // Favorite restaurants (lists of restaurant ids)
    @GET("api/favorites")
    suspend fun favorites(): List<String>

    @PUT("api/favorites/{id}")
    suspend fun addFavorite(@Path("id") id: String): List<String>

    @DELETE("api/favorites/{id}")
    suspend fun removeFavorite(@Path("id") id: String): List<String>

    @POST("api/orders")
    suspend fun createOrder(@Body body: CreateOrderRequest): Order

    @POST("api/orders/{id}/pay")
    suspend fun payOrder(@Path("id") id: String, @Body body: PayRequest): Order

    @GET("api/orders/mine")
    suspend fun myOrders(): List<HistoryOrder>

    @GET("api/orders/{id}")
    suspend fun order(@Path("id") id: String): OrderDetail

    @PATCH("api/orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") id: String): Order

    // Ratings
    @GET("api/reviews/order/{id}")
    suspend fun orderReviews(@Path("id") id: String): List<Review>

    @POST("api/reviews")
    suspend fun createReview(@Body body: CreateReviewRequest): Review

    // Average, count and latest comments of a restaurant
    @GET("api/reviews/restaurant/{id}")
    suspend fun restaurantReviews(@Path("id") id: String): ReviewsResponse

    // Driver
    @GET("api/orders/available")
    suspend fun availableOrders(): List<AvailableOrder>

    @GET("api/orders/deliveries")
    suspend fun deliveries(): List<Delivery>

    @PATCH("api/orders/{id}/take")
    suspend fun takeOrder(@Path("id") id: String): Order

    @PATCH("api/orders/{id}/pickup")
    suspend fun pickupOrder(@Path("id") id: String): Order

    @PATCH("api/orders/{id}/deliver")
    suspend fun deliverOrder(@Path("id") id: String, @Body body: DeliverRequest): Order
}

// Creates the Retrofit client once and shares it with the whole app (Api.service.login(...))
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

    // Retrofit builds the real implementation of ApiService; Gson converts between JSON and the data classes
    val service: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
