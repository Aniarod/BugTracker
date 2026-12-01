
package com.example.bugtracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bugtracker.data.Issue
import com.example.bugtracker.data.IssueDatabase
import com.example.bugtracker.data.IssueRepository
import com.example.bugtracker.sync.SyncScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IssueViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = IssueRepository(
        IssueDatabase.getDatabase(application).issueDao()
    )

    val issues = repository.allIssues.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        scheduleSync()
    }

    private fun scheduleSync() {
        SyncScheduler.schedule(getApplication<Application>())
    }

    fun addIssue(
        title: String,
        description: String,
        priority: String,
        status: String = "Open"
    ) {
        if (title.isBlank() || description.isBlank()) return

        viewModelScope.launch {
            repository.insertIssue(
                Issue(
                    title = title.trim(),
                    description = description.trim(),
                    priority = priority,
                    status = status
                )
            )

            scheduleSync()
        }
    }

    fun updateIssue(issue: Issue) {
        viewModelScope.launch {
            repository.updateIssue(issue)
            scheduleSync()
        }
    }

    fun deleteIssue(issue: Issue) {
        viewModelScope.launch {
            repository.deleteIssue(issue)
            scheduleSync()
        }
    }
}
