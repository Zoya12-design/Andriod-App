package com.studyflow.planner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyflow.planner.ui.StudyViewModel
import com.studyflow.planner.ui.components.InfoRow
import com.studyflow.planner.ui.components.StatCard
import com.studyflow.planner.ui.components.StudyLogo
import com.studyflow.planner.ui.theme.SoftBlue
import com.studyflow.planner.ui.theme.SoftLilac

@Composable
fun ProfileScreen(
    viewModel: StudyViewModel,
    contentPadding: PaddingValues,
    onResetRequest: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val completed = tasks.count { it.completed }
    val pending = tasks.count { !it.completed }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StudyLogo(size = 64.dp)
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(text = "StudyFlow", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Smart Student Planner",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Version 1.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = "Completed",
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
                StatCard(
                    label = "Subjects",
                    value = subjects.size,
                    tint = SoftLilac,
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "App information", style = MaterialTheme.typography.titleMedium)
                    InfoRow(label = "App name", value = "StudyFlow")
                    InfoRow(label = "Version", value = "1.0")
                    InfoRow(label = "Storage", value = "On this device")
                    InfoRow(label = "Connection", value = "Works offline")
                    InfoRow(label = "Total tasks", value = tasks.size.toString())
                    InfoRow(label = "Completed tasks", value = completed.toString())
                    InfoRow(label = "Pending tasks", value = pending.toString())
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "About StudyFlow", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "StudyFlow helps students plan study tasks, group them by subject, set priorities and due dates, and track what is still pending.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Everything is saved locally on this phone with SharedPreferences. There is no account, server, or internet connection required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Created for Vibe Coding & AI Agents, Batch 20, Session 18.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            OutlinedButton(
                onClick = onResetRequest,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null)
                Text(text = "Reset all tasks", modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
            }
        }
    }
}
