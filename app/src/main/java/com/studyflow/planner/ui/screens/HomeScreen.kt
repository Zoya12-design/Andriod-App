package com.studyflow.planner.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyflow.planner.ui.StudyViewModel
import com.studyflow.planner.ui.components.EmptyState
import com.studyflow.planner.ui.components.SectionTitle
import com.studyflow.planner.ui.components.StatCard
import com.studyflow.planner.ui.components.StudyLogo
import com.studyflow.planner.ui.components.TaskCard
import com.studyflow.planner.ui.theme.SoftBlue
import com.studyflow.planner.ui.theme.SoftLilac
import com.studyflow.planner.util.DateFormats

@Composable
fun HomeScreen(
    viewModel: StudyViewModel,
    contentPadding: PaddingValues,
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val today = DateFormats.today()
    val total = tasks.size
    val completed = tasks.count { it.completed }
    val pending = total - completed
    val progress = if (total == 0) 0f else completed.toFloat() / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 650),
        label = "overallProgress"
    )
    val todayTasks = tasks.filter { it.dueDate == today }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StudyLogo(size = 52.dp)
                    Column(modifier = Modifier.padding(start = 14.dp)) {
                        Text(
                            text = "StudyFlow",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Smart Student Planner",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Text(
                    text = DateFormats.greeting(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = DateFormats.formatLong(today),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Plan today's study work and keep every subject moving.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        label = "Total",
                        value = total,
                        tint = SoftLilac,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Done",
                        value = completed,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Pending",
                        value = pending,
                        tint = SoftBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.size(78.dp),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surface,
                                strokeWidth = 8.dp
                            )
                            Text(
                                text = "${(animatedProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(
                                text = "Overall progress",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (total == 0) {
                                    "Add a task to start tracking progress."
                                } else {
                                    "$completed of $total tasks completed"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface
                            )
                        }
                    }
                }
            }
            item {
                SectionTitle(
                    title = "Today's study tasks",
                    trailing = todayTasks.size.toString()
                )
            }
            if (todayTasks.isEmpty()) {
                item {
                    EmptyState(
                        title = "Nothing due today",
                        message = "Your day is clear. Add a study task when you are ready.",
                        icon = Icons.Filled.EventAvailable,
                        actionLabel = "Quick Add Task",
                        onAction = onAddTask
                    )
                }
            } else {
                items(todayTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { checked -> viewModel.toggleTask(task.id, checked) },
                        onEdit = { onEditTask(task.id) },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }
            item {
                Button(
                    onClick = onAddTask,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(
                        text = "Quick Add Task",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
