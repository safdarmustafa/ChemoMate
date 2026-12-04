package com.chemomate.app.domain.model

data class SymptomEntry(
    val id: String = "",
    val patientUid: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val painLevel: Int = 0,
    val painLocation: String? = null,
    val nausea: Int = 0,
    val fatigue: Int = 0,
    val appetite: Int = 0,
    val sleep: Int = 0,
    val mood: String = "okay",
    val notes: String? = null,
    val hasAlert: Boolean = false
)
