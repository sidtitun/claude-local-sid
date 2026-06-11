package com.interviewace.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun SetupScreen(onSave: (String) -> Unit) {
    var key by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("InterviewAce", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Practice realistic mock interviews with Claude. Enter your Anthropic API key " +
                "to get started — it is stored encrypted on this device only and sent " +
                "directly to Anthropic, never to any third-party server.",
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            label = { Text("Anthropic API key (sk-ant-...)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { onSave(key) },
            enabled = key.trim().startsWith("sk-ant-"),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Save & Continue")
        }
        Text(
            "Get a key at console.anthropic.com. You pay only for what you use — " +
                "a full mock interview typically costs a few cents.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
