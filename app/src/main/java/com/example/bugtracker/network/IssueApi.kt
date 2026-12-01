
package com.example.bugtracker.network

import com.example.bugtracker.data.Issue
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface IssueApi {

    @PUT("users/{userId}/issues/{issueId}.json")
    suspend fun upsertIssue(
        @Path("userId") userId: String,
        @Path("issueId") issueId: String,
        @Query("auth") token: String,
        @Body issue: Issue
    ): Response<Issue>

    @DELETE("users/{userId}/issues/{issueId}.json")
    suspend fun deleteIssue(
        @Path("userId") userId: String,
        @Path("issueId") issueId: String,
        @Query("auth") token: String
    ): Response<Unit>
}
