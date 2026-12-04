package com.chemomate.app.domain.model

data class MedicalReport(
    val id: String = "",
    val patientUid: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String = "",
    val extractedText: String = "",
    val aiExplanation: String = "",
    val reportType: String = "other",
    val title: String = ""
)
