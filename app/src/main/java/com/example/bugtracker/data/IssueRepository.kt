
package com.example.bugtracker.data

import kotlinx.coroutines.flow.Flow

class IssueRepository(
    private val issueDao: IssueDao
) {

    val allIssues: Flow<List<Issue>> =
        issueDao.getAllIssues()

    suspend fun insertIssue(issue: Issue) {

        issueDao.insertIssue(issue)
    }

    suspend fun getIssueById(id: String): Issue? {

        return issueDao.getIssueById(id)
    }

    suspend fun updateIssue(issue: Issue) {

        issueDao.updateIssue(
            issue.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING"
            )
        )
    }

    suspend fun deleteIssue(issue: Issue) {

        issueDao.deleteIssue(
            issue.id,
            System.currentTimeMillis()
        )
    }

    suspend fun getPendingIssues(): List<Issue> {

        return issueDao.getPendingIssues()
    }
}
