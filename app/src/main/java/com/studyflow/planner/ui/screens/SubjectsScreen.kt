package com.studyflow.planner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyflow.planner.ui.StudyViewModel
import com.studyflow.planner.ui.components.ConfirmDialog
import com.studyflow.planner.ui.components.EmptyState
import com.studyflow.planner.ui.components.TaskCard

@Composable
fun SubjectsScreen(
    viewModel: StudyViewModel,
    contentPadding: PaddingValues,
    onOpenSubject: (String) -> Unit,
    onMessage: (String) -> Unit
) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var newName by rememberSaveable { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(text = "Subjects", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Organize study work by subject and open each list.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )
                if (subjects.isEmpty()) {
                    EmptyState(
                        title = "No subjects yet",
                        message = "Add a subject such as Mathematics or Physics.",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        actionLabel = "Add Subject",
                        onAction = { showAdd = true }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(subjects, key = { it }) { name ->
                            val count = tasks.count { it.subject.equals(name, ignoreCase = true) }
                            val pending = tasks.count {
                                it.subject.equals(name, ignoreCase = true) && !it.completed
                            }
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSubject(name) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (count == 1) "1 task · $pending pending" else "$count tasks · $pending pending",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    IconButton(onClick = { pendingDelete = name }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Remove subject",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Icon(
                                        Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                newName = ""
                nameError = null
                showAdd = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(contentPadding)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add subject")
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add subject") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = {
                        newName = it
                        nameError = null
                    },
                    label = { Text("Subject name") },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { error -> { Text(error) } },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val error = viewModel.addSubject(newName)
                        if (error == null) {
                            showAdd = false
                            newName = ""
                            onMessage("Subject added")
                        } else {
                            nameError = error
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }

    pendingDelete?.let { name ->
        ConfirmDialog(
            title = "Remove $name?",
            message = "The subject will be removed. Tasks that use it must be deleted first.",
            confirmLabel = "Remove",
            destructive = true,
            onConfirm = {
                val error = viewModel.deleteSubject(name)
                pendingDelete = null
                onMessage(error ?: "Subject removed")
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
fun SubjectDetailScreen(
    viewModel: StudyViewModel,
    subjectName: String,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onEditTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddTask: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val subjectTasks = tasks.filter { it.subject.equals(subjectName, ignoreCase = true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(text = subjectName, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = if (subjectTasks.size == 1) "1 task" else "${subjectTasks.size} tasks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (subjectTasks.isEmpty()) {
                EmptyState(
                    title = "No tasks for this subject",
                    message = "Add a task and choose $subjectName to see it here.",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    actionLabel = "Add Task",
                    onAction = onAddTask
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(subjectTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onToggle = { checked -> viewModel.toggleTask(task.id, checked) },
                            onEdit = { onEditTask(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }
}
