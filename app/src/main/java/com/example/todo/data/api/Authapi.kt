// data/api/AuthApi.kt

package com.example.todo.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Data class for a user to be registered.
// Used as the request body for the registration API call.
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

// Data class to represent the expected response from the registration API.
// This response should contain the authentication token and the user's name.
data class AuthResponse(
    val token: String,
    val userName: String
)

/**
 * The data class for a user profile returned from the API.

 */
data class UserData(
    val id: Int,
    val first_name: String,
    val last_name: String,
    val email: String,
    val avatar: String
)

interface AuthApi {
    @POST("register")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<AuthResponse>

    // A GET annotation with a path for a more realistic API.
    @GET("users")
    suspend fun getAllUsers(): Response<List<UserData>>
}
