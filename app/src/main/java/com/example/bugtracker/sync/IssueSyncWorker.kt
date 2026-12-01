
package com.example.bugtracker.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bugtracker.data.IssueDatabase
import com.example.bugtracker.network.FirebaseSessionManager
import com.example.bugtracker.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class IssueSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "IssueSyncWorker"
        private const val MAX_ATTEMPTS = 5
    }

    private fun isRetryable(code: Int): Boolean {
        return code == 401 ||
                code == 408 ||
                code == 429 ||
                code in 500..599
    }

    private fun retryOrFail(): Result {
        return if (runAttemptCount + 1 < MAX_ATTEMPTS) {
            Log.w(TAG, "Scheduling synchronization retry")
            Result.retry()
        } else {
            Log.e(TAG, "Maximum synchronization attempts reached")
            Result.failure()
        }
    }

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

            var hasRetryableFailures = false
            var hasPermanentFailures = false

            for (issue in pendingIssues) {

                try {

                    val response = if (issue.isDeleted) {

                        api.deleteIssue(
                            userId = session.userId,
                            issueId = issue.id,
                            token = session.idToken
                        )

                    } else {

                        api.upsertIssue(
                            userId = session.userId,
                            issueId = issue.id,
                            token = session.idToken,
                            issue = issue.copy(
                                syncStatus = "SYNCED"
                            )
                        )
                    }

                    if (response.isSuccessful) {

                        if (issue.isDeleted) {

                            issueDao.permanentlyDeleteIssue(
                                issue.id,
                                issue.updatedAt
                            )

                        } else {

                            issueDao.markAsSynced(
                                issue.id,
                                issue.updatedAt
                            )
                        }

                    } else {

                        val code = response.code()

                        Log.w(
                            TAG,
                            "Synchronization HTTP error: $code"
                        )

                        if (isRetryable(code)) {
                            hasRetryableFailures = true
                        } else {
                            hasPermanentFailures = true
                        }
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: IOException) {

                    Log.w(TAG, "Network communication failed")
                    hasRetryableFailures = true

                } catch (e: HttpException) {

                    Log.w(TAG, "HTTP error: ${e.code()}")

                    if (isRetryable(e.code())) {
                        hasRetryableFailures = true
                    } else {
                        hasPermanentFailures = true
                    }

                } catch (e: Exception) {

                    Log.e(
                        TAG,
                        "Unexpected issue synchronization error"
                    )

                    hasPermanentFailures = true
                }
            }

            when {
                hasRetryableFailures -> retryOrFail()
                hasPermanentFailures -> Result.failure()
                else -> Result.success()
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: IOException) {

            Log.w(TAG, "Network unavailable")
            retryOrFail()

        } catch (e: HttpException) {

            Log.w(TAG, "Session HTTP error: ${e.code()}")

            if (isRetryable(e.code())) {
                retryOrFail()
            } else {
                Result.failure()
            }

        } catch (e: Exception) {

            Log.e(TAG, "Unexpected synchronization failure")
            Result.failure()
        }
    }
}
