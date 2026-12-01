
package com.example.bugtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bugtracker.data.Issue
import com.example.bugtracker.ui.theme.BugTrackerTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            BugTrackerTheme {
                BugTrackerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugTrackerScreen(
    issueViewModel: IssueViewModel = viewModel()
) {

    val issues by issueViewModel.issues
        .collectAsStateWithLifecycle()

    var title by rememberSaveable {
        mutableStateOf("")
    }

    var description by rememberSaveable {
        mutableStateOf("")
    }

    var priority by rememberSaveable {
        mutableStateOf("Medium")
    }

    var status by rememberSaveable {
        mutableStateOf("Open")
    }

    var editingId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var deleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    fun clearForm() {
        title = ""
        description = ""
        priority = "Medium"
        status = "Open"
        editingId = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("BugTracker")
                }
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            item {
                Text(
                    text = "Issue management system",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Text(
                    text = if (editingId == null)
                        "Create Issue"
                    else
                        "Edit Issue",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Issue title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Priority")

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Low", "Medium", "High")
                        .forEach { option ->

                            FilterChip(
                                selected = priority == option,
                                onClick = {
                                    priority = option
                                },
                                label = {
                                    Text(option)
                                }
                            )
                        }
                }
            }

            item {
                Text("Status")

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Open",
                        "In Progress",
                        "Closed"
                    ).forEach { option ->

                        FilterChip(
                            selected = status == option,
                            onClick = {
                                status = option
                            },
                            label = {
                                Text(option)
                            }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {

                        if (editingId == null) {

                            issueViewModel.addIssue(
                                title,
                                description,
                                priority,
                                status
                            )

                        } else {

                            val existingIssue =
                                issues.find {
                                    it.id == editingId
                                }

                            existingIssue?.let {

                                issueViewModel.updateIssue(
                                    it.copy(
                                        title = title.trim(),
                                        description =
                                            description.trim(),
                                        priority = priority,
                                        status = status
                                    )
                                )
                            }
                        }

                        clearForm()
                    },
                    enabled = title.isNotBlank() &&
                            description.isNotBlank() &&
                            (editingId == null ||
                                    issues.any { it.id == editingId }),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (editingId == null)
                            "Save Issue"
                        else
                            "Update Issue"
                    )
                }

                if (editingId != null) {

                    OutlinedButton(
                        onClick = { clearForm() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel")
                    }
                }
            }

            item {
                HorizontalDivider()

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Reported Issues (${issues.size})",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            if (issues.isEmpty()) {

                item {
                    Text("No issues reported yet.")
                }
            }

            items(
                items = issues,
                key = { it.id }
            ) { issue ->

                IssueCard(
                    issue = issue,
                    onEdit = {

                        editingId = issue.id
                        title = issue.title
                        description = issue.description
                        priority = issue.priority
                        status = issue.status
                    },
                    onDelete = {
                        deleteId = issue.id
                    }
                )
            }

            item {
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
            }
        }
    }

    if (deleteId != null) {

        AlertDialog(
            onDismissRequest = {
                deleteId = null
            },
            title = {
                Text("Delete Issue")
            },
            text = {
                Text(
                    "Are you sure you want to delete this issue?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        issues.find {
                            it.id == deleteId
                        }?.let {
                            issueViewModel.deleteIssue(it)
                        }

                        if (editingId == deleteId) {
                            clearForm()
                        }

                        deleteId = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        deleteId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun IssueCard(
    issue: Issue,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val priorityColor = when (issue.priority) {

        "High" -> Color(0xFFB3261E)

        "Medium" -> Color(0xFF9A6700)

        else -> Color(0xFF287D3C)
    }

    val formattedDate = SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale.getDefault()
    ).format(Date(issue.createdAt))

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = issue.title,
                style = MaterialTheme.typography.titleLarge
            )

            Text(issue.description)

            Text(
                text = "Priority: ${issue.priority}",
                color = priorityColor
            )

            Text("Status: ${issue.status}")

            Text("Created: $formattedDate")

            Text(
                text = "Sync: ${issue.syncStatus}",
                style = MaterialTheme.typography.bodySmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                TextButton(onClick = onEdit) {
                    Text("Edit")
                }

                TextButton(onClick = onDelete) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
