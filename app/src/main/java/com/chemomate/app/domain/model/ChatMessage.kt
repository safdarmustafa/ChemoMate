package com.chemomate.app.domain.model

data class ChatMessage(
    val id: String = "",
    val patientUid: String = "",
    val role: String = "user",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
