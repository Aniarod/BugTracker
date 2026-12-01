
package com.example.bugtracker.network

import android.content.Context
import com.example.bugtracker.BuildConfig
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class FirebaseSession(
    val userId: String,
    val idToken: String
)

object FirebaseSessionManager {

    private val mutex = Mutex()

    private val tokenApi: FirebaseTokenApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://securetoken.googleapis.com/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(FirebaseTokenApi::class.java)
    }

    suspend fun getSession(
        context: Context
    ): FirebaseSession = mutex.withLock {

        val preferences =
            context.applicationContext.getSharedPreferences(
                "firebase_session",
                Context.MODE_PRIVATE
            )

        val userId =
            preferences.getString("user_id", null)

        val idToken =
            preferences.getString("id_token", null)

        val refreshToken =
            preferences.getString("refresh_token", null)

        val expiresAt =
            preferences.getLong("expires_at", 0L)

        val currentTime = System.currentTimeMillis()

        if (
            !userId.isNullOrBlank() &&
            !idToken.isNullOrBlank() &&
            currentTime < expiresAt - 60000L
        ) {
            return@withLock FirebaseSession(
                userId = userId,
                idToken = idToken
            )
        }

        if (!refreshToken.isNullOrBlank()) {

            val response = tokenApi.refreshToken(
                apiKey = BuildConfig.FIREBASE_API_KEY,
                refreshToken = refreshToken
            )

            val expiration =
                System.currentTimeMillis() +
                        response.expiresIn.toLong() * 1000L

            preferences.edit()
                .putString("user_id", response.userId)
                .putString("id_token", response.idToken)
                .putString(
                    "refresh_token",
                    response.refreshToken
                )
                .putLong("expires_at", expiration)
                .apply()

            return@withLock FirebaseSession(
                userId = response.userId,
                idToken = response.idToken
            )
        }

        val response =
            FirebaseAuthClient.signInAnonymously()

        val expiration =
            System.currentTimeMillis() +
                    response.expiresIn.toLong() * 1000L

        preferences.edit()
            .putString("user_id", response.localId)
            .putString("id_token", response.idToken)
            .putString(
                "refresh_token",
                response.refreshToken
            )
            .putLong("expires_at", expiration)
            .apply()

        FirebaseSession(
            userId = response.localId,
            idToken = response.idToken
        )
    }
}
