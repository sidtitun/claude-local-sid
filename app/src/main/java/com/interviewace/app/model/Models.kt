package com.interviewace.app.model

enum class InterviewMode(val title: String, val description: String) {
    BEHAVIORAL("Behavioral", "STAR-based questions about past experience"),
    TECHNICAL("Technical", "Concept and problem-solving questions for your role"),
    SYSTEM_DESIGN("System Design", "One open-ended design problem with deep dives"),
    HR_SCREEN("HR Screen", "Motivation, fit and career-story questions"),
}

data class InterviewConfig(
    val mode: InterviewMode = InterviewMode.BEHAVIORAL,
    val role: String = "",
    val experienceLevel: String = "Mid-level",
    val jobDescription: String = "",
)

enum class Sender { CANDIDATE, INTERVIEWER }

data class ChatMessage(
    val sender: Sender,
    val text: String,
)
