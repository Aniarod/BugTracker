
package com.example.bugtracker.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query

data class FirebaseTokenResponse(

    @SerializedName("id_token")
    val idToken: String,

    @SerializedName("refresh_token")
    val refreshToken: String,

    @SerializedName("expires_in")
    val expiresIn: String,

    @SerializedName("user_id")
    val userId: String
)

interface FirebaseTokenApi {

    @FormUrlEncoded
    @POST("v1/token")
    suspend fun refreshToken(
        @Query("key") apiKey: String,
        @Field("grant_type")
        grantType: String = "refresh_token",
        @Field("refresh_token")
        refreshToken: String
    ): FirebaseTokenResponse
}
