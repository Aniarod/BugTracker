
package com.example.bugtracker.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bugtracker.data.IssueDatabase
import com.example.bugtracker.network.FirebaseSessionManager
import com.example.bugtracker.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import android.util.Log

class IssueSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {

        return try {

            val issueDao =
                IssueDatabase.getDatabase(
                    applicationContext
                ).issueDao()

            val pendingIssues =
                issueDao.getPendingIssues()

            if (pendingIssues.isEmpty()) {
                return Result.success()
            }

            val session =
                FirebaseSessionManager.getSession(
                    applicationContext
                )

            val api = RetrofitClient.api

            var hasFailures = false

            for (issue in pendingIssues) {

                try {

                    if (issue.isDeleted) {

                        val response = api.deleteIssue(
                            userId = session.userId,
                            issueId = issue.id,
                            token = session.idToken
                        )

                        if (response.isSuccessful) {

                            issueDao.permanentlyDeleteIssue(
                                issue.id,
                                issue.updatedAt
                            )

                        } else {
                            hasFailures = true
                        }

                    } else {

                        val response = api.upsertIssue(
                            userId = session.userId,
                            issueId = issue.id,
                            token = session.idToken,
                            issue = issue.copy(
                                syncStatus = "SYNCED"
                            )
                        )

                        if (response.isSuccessful) {

                            issueDao.markAsSynced(
                                issue.id,
                                issue.updatedAt
                            )

                        } else {
                            hasFailures = true
                        }
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    Log.e(
                        "IssueSyncWorker",
                        "Issue synchronization failed"
                    )

                    hasFailures = true
                }
            }

            if (hasFailures) {
                Result.retry()
            } else {
                Result.success()
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e(
                "IssueSyncWorker",
                "Synchronization failed"
            )

            Result.retry()
        }
    }
}
