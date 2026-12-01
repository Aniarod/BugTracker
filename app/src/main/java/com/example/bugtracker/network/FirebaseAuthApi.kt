package com.example.bugtracker.network

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

data class AnonymousSignInRequest(
    val returnSecureToken: Boolean = true
)

data class FirebaseAuthResponse(
    val idToken: String,
    val refreshToken: String,
    val expiresIn: String,
    val localId: String
)

interface FirebaseAuthApi {

    @POST("v1/accounts:signUp")
    suspend fun signInAnonymously(
        @Query("key") apiKey: String,
        @Body request: AnonymousSignInRequest
    ): FirebaseAuthResponse
}
