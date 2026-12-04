package com.chemomate.app.domain.model

data class JournalEntry(
    val id: String = "",
    val patientUid: String = "",
    val title: String = "",
    val content: String = "",
    val mood: String = "okay",
    val timestamp: Long = System.currentTimeMillis()
)
