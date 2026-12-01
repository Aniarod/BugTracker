
package com.example.bugtracker.network

import com.example.bugtracker.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val api: IssueApi by lazy {

        require(
            BuildConfig.FIREBASE_DATABASE_URL.isNotBlank()
        ) {
            "Firebase Database URL is missing"
        }

        Retrofit.Builder()
            .baseUrl(BuildConfig.FIREBASE_DATABASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(IssueApi::class.java)
    }
}
