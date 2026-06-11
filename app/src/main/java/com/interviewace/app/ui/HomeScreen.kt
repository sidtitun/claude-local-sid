package com.interviewace.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.interviewace.app.model.InterviewConfig
import com.interviewace.app.model.InterviewMode

private val EXPERIENCE_LEVELS = listOf("Entry-level", "Mid-level", "Senior", "Staff/Lead")

@Composable
fun HomeScreen(
    config: InterviewConfig,
    onConfigChange: (InterviewConfig) -> Unit,
    onStart: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Set up your interview", style = MaterialTheme.typography.headlineSmall)

        Text("Interview type", style = MaterialTheme.typography.titleMedium)
        InterviewMode.entries.forEach { mode ->
            Card(
                onClick = { onConfigChange(config.copy(mode = mode)) },
                colors = CardDefaults.cardColors(
                    containerColor = if (config.mode == mode) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(mode.title, style = MaterialTheme.typography.titleSmall)
                    Text(mode.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        OutlinedTextField(
            value = config.role,
            onValueChange = { onConfigChange(config.copy(role = it)) },
            label = { Text("Target role (e.g. Android Developer)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Experience level", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            EXPERIENCE_LEVELS.chunked(2).forEach { row ->
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { level ->
                        FilterChip(
                            selected = config.experienceLevel == level,
                            onClick = { onConfigChange(config.copy(experienceLevel = level)) },
                            label = { Text(level) },
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = config.jobDescription,
            onValueChange = { onConfigChange(config.copy(jobDescription = it)) },
            label = { Text("Paste job description (optional, makes questions specific)") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
        )

        Button(
            onClick = onStart,
            enabled = config.role.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Start Interview")
        }
    }
}
