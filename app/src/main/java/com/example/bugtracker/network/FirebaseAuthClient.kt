
package com.example.bugtracker.network

import com.example.bugtracker.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object FirebaseAuthClient {

    private const val BASE_URL =
        "https://identitytoolkit.googleapis.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    private val authApi: FirebaseAuthApi by lazy {
        retrofit.create(FirebaseAuthApi::class.java)
    }

    suspend fun signInAnonymously(): FirebaseAuthResponse {

        require(BuildConfig.FIREBASE_API_KEY.isNotBlank()) {
            "Firebase API Key is missing"
        }

        return authApi.signInAnonymously(
            apiKey = BuildConfig.FIREBASE_API_KEY,
            request = AnonymousSignInRequest()
        )
    }
}
