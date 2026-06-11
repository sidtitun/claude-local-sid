package com.interviewace.app.data

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.MessageParam
import com.anthropic.models.messages.ThinkingConfigAdaptive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.jvm.optionals.getOrNull

/**
 * Wraps the official Anthropic Java SDK. The API is stateless, so the full
 * conversation history is sent on every turn; responses stream back over SSE
 * so the interviewer's reply renders token by token.
 */
class ClaudeInterviewer(apiKey: String) {

    private val client: AnthropicClient = AnthropicOkHttpClient.builder()
        .apiKey(apiKey)
        .build()

    private val history = mutableListOf<MessageParam>()

    fun reset() = history.clear()

    /**
     * Appends [userText] to the conversation and streams the interviewer's reply.
     * The complete reply is appended to history when the stream finishes, so the
     * next turn carries full context.
     */
    fun sendAndStream(systemPrompt: String, userText: String): Flow<String> = flow {
        history += MessageParam.builder()
            .role(MessageParam.Role.USER)
            .content(userText)
            .build()

        val params = MessageCreateParams.builder()
            .model("claude-opus-4-8")
            .maxTokens(8192L)
            .thinking(ThinkingConfigAdaptive.builder().build())
            .system(systemPrompt)
            .messages(history.toList())
            .build()

        val reply = StringBuilder()
        client.messages().createStreaming(params).use { streamResponse ->
            val events = streamResponse.stream().iterator()
            while (events.hasNext()) {
                val event = events.next()
                val delta = event.contentBlockDelta().getOrNull() ?: continue
                val text = delta.delta().text().getOrNull()?.text() ?: continue
                reply.append(text)
                emit(text)
            }
        }

        history += MessageParam.builder()
            .role(MessageParam.Role.ASSISTANT)
            .content(reply.toString())
            .build()
    }.flowOn(Dispatchers.IO)
}
