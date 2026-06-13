package com.interviewace.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.AnthropicException
import com.interviewace.app.data.ApiKeyStore
import com.interviewace.app.data.ClaudeInterviewer
import com.interviewace.app.data.InterviewPrompts
import com.interviewace.app.model.ChatMessage
import com.interviewace.app.model.InterviewConfig
import com.interviewace.app.model.Sender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InterviewUiState(
    val hasApiKey: Boolean = false,
    val config: InterviewConfig = InterviewConfig(),
    val messages: List<ChatMessage> = emptyList(),
    val streamingReply: String = "",
    val isStreaming: Boolean = false,
    val isFinished: Boolean = false,
    val error: String? = null,
)

class InterviewViewModel(app: Application) : AndroidViewModel(app) {

    private val keyStore = ApiKeyStore(app)
    private var client: AnthropicClient? = null
    private var interviewer: ClaudeInterviewer? = null
    private var systemPrompt: String = ""

    private val _state = MutableStateFlow(InterviewUiState(hasApiKey = keyStore.apiKey() != null))
    val state: StateFlow<InterviewUiState> = _state.asStateFlow()

    fun saveApiKey(key: String) {
        keyStore.saveApiKey(key)
        _state.update { it.copy(hasApiKey = true) }
    }

    fun updateConfig(config: InterviewConfig) {
        _state.update { it.copy(config = config) }
    }

    fun startInterview() {
        val apiKey = keyStore.apiKey() ?: run {
            _state.update { it.copy(hasApiKey = false) }
            return
        }
        val config = _state.value.config
        systemPrompt = InterviewPrompts.systemPrompt(config)
        if (client == null) {
            client = AnthropicOkHttpClient.builder().apiKey(apiKey).build()
        }
        interviewer = ClaudeInterviewer(client!!).also { it.reset() }
        _state.update { it.copy(messages = emptyList(), isFinished = false, error = null) }
        streamTurn(InterviewPrompts.KICKOFF, showUserTurn = false)
    }

    fun sendAnswer(text: String) {
        if (text.isBlank() || _state.value.isStreaming) return
        streamTurn(text.trim(), showUserTurn = true)
    }

    fun finishInterview() {
        if (_state.value.isStreaming) return
        _state.update { it.copy(isFinished = true) }
        streamTurn(InterviewPrompts.FINISH, showUserTurn = false)
    }

    private fun streamTurn(userText: String, showUserTurn: Boolean) {
        val claude = interviewer ?: return
        viewModelScope.launch {
            _state.update {
                it.copy(
                    messages = if (showUserTurn) {
                        it.messages + ChatMessage(Sender.CANDIDATE, userText)
                    } else it.messages,
                    streamingReply = "",
                    isStreaming = true,
                    error = null,
                )
            }
            val buffer = StringBuilder()
            claude.sendAndStream(systemPrompt, userText)
                .catch { e ->
                    val message = when (e) {
                        is AnthropicException -> e.message ?: "API error"
                        else -> e.message ?: "Network error"
                    }
                    _state.update { it.copy(error = message, isStreaming = false) }
                }
                .onCompletion {
                    _state.update { s ->
                        if (s.streamingReply.isNotEmpty()) {
                            s.copy(
                                messages = s.messages + ChatMessage(Sender.INTERVIEWER, s.streamingReply),
                                streamingReply = "",
                                isStreaming = false,
                            )
                        } else s.copy(isStreaming = false)
                    }
                }
                .collect { token ->
                    buffer.append(token)
                    if (buffer.length % 20 == 0) {
                        _state.update { it.copy(streamingReply = buffer.toString()) }
                    }
                }
            if (buffer.isNotEmpty()) {
                _state.update { it.copy(streamingReply = buffer.toString()) }
            }
        }
    }
}
