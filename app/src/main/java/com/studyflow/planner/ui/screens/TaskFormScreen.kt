package com.studyflow.planner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyflow.planner.data.Priority
import com.studyflow.planner.ui.StudyViewModel
import com.studyflow.planner.ui.components.StudyLogo
import com.studyflow.planner.util.DateFormats

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    viewModel: StudyViewModel,
    contentPadding: PaddingValues,
    taskId: String?,
    initialSubject: String = "",
    onBack: () -> Unit,
    onSaved: (String) -> Unit
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val existing = taskId?.let { id -> tasks.firstOrNull { it.id == id } }
    if (taskId != null && existing == null) {
        MissingTaskState(contentPadding = contentPadding, onBack = onBack)
    } else {
        TaskFormContent(
            viewModel = viewModel,
            contentPadding = contentPadding,
            taskId = taskId,
            existing = existing,
            initialSubject = initialSubject,
            onBack = onBack,
            onSaved = onSaved
        )
    }
}

@Composable
private fun MissingTaskState(contentPadding: PaddingValues, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("This task is no longer available.", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
            Text("Go back")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskFormContent(
    viewModel: StudyViewModel,
    contentPadding: PaddingValues,
    taskId: String?,
    existing: com.studyflow.planner.data.Task?,
    initialSubject: String,
    onBack: () -> Unit,
    onSaved: (String) -> Unit
) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    var title by rememberSaveable(taskId) { mutableStateOf(existing?.title.orEmpty()) }
    var subject by rememberSaveable(taskId) {
        mutableStateOf(existing?.subject ?: initialSubject)
    }
    var description by rememberSaveable(taskId) { mutableStateOf(existing?.description.orEmpty()) }
    var dueDate by rememberSaveable(taskId) { mutableStateOf(existing?.dueDate ?: DateFormats.today()) }
    var priorityName by rememberSaveable(taskId) {
        mutableStateOf((existing?.priority ?: Priority.MEDIUM).name)
    }
    var titleError by remember { mutableStateOf<String?>(null) }
    var subjectError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val priority = Priority.fromName(priorityName)
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val isEdit = existing != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                StudyLogo(size = 36.dp)
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(
                        text = if (isEdit) "Edit Task" else "Add New Task",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Title, subject, and due date are required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) titleError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Task title") },
                placeholder = { Text("Revise chapter 4") },
                singleLine = true,
                isError = titleError != null,
                supportingText = titleError?.let { error -> { Text(error) } },
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = subject,
                onValueChange = {
                    subject = it
                    if (it.isNotBlank()) subjectError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Subject name") },
                placeholder = { Text("Mathematics") },
                singleLine = true,
                isError = subjectError != null,
                supportingText = subjectError?.let { error -> { Text(error) } },
                shape = RoundedCornerShape(16.dp)
            )

            if (subjects.isNotEmpty()) {
                Text(
                    text = "Or choose a subject",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.forEach { name ->
                        FilterChip(
                            selected = subject.equals(name, ignoreCase = true),
                            onClick = {
                                subject = name
                                subjectError = null
                            },
                            label = { Text(name) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                label = { Text("Task description") },
                placeholder = { Text("What do you need to study?") },
                shape = RoundedCornerShape(16.dp)
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = DateFormats.format(dueDate),
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    label = { Text("Due date") },
                    trailingIcon = {
                        Icon(Icons.Filled.DateRange, contentDescription = "Choose date")
                    },
                    shape = RoundedCornerShape(16.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            Text(text = "Priority", style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Priority.entries.forEachIndexed { index, item ->
                    SegmentedButton(
                        selected = priority == item,
                        onClick = { priorityName = item.name },
                        shape = SegmentedButtonDefaults.itemShape(index, Priority.entries.size),
                        icon = {}
                    ) {
                        Text(item.label)
                    }
                }
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanSubject = subject.trim()
                    var valid = true
                    titleError = if (cleanTitle.isEmpty()) {
                        valid = false
                        "Task title is required."
                    } else {
                        null
                    }
                    subjectError = if (cleanSubject.isEmpty()) {
                        valid = false
                        "Subject name is required."
                    } else {
                        null
                    }
                    if (!valid) {
                        focusManager.clearFocus()
                        keyboard?.hide()
                        return@Button
                    }
                    if (isEdit && taskId != null) {
                        viewModel.updateTask(
                            id = taskId,
                            title = cleanTitle,
                            subject = cleanSubject,
                            description = description,
                            dueDate = dueDate,
                            priority = priority
                        )
                        onSaved("Task updated")
                    } else {
                        viewModel.addTask(
                            title = cleanTitle,
                            subject = cleanSubject,
                            description = description,
                            dueDate = dueDate,
                            priority = priority
                        )
                        onSaved("Task saved")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 20.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isEdit) "Update Task" else "Save Task")
            }
        }
    }

    if (showDatePicker) {
        DueDatePicker(
            initialDate = dueDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selected ->
                dueDate = selected
                showDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDatePicker(
    initialDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = DateFormats.toPickerMillis(initialDate)
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        onDateSelected(DateFormats.fromPickerMillis(millis))
                    } else {
                        onDismiss()
                    }
                }
            ) { Text("Select") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
