package com.chemomate.app.domain.model

data class TreatmentEvent(
    val id: String = "",
    val patientUid: String = "",
    val type: String = "chemo",
    val title: String = "",
    val date: Long = 0L,
    val time: String? = null,
    val location: String? = null,
    val notes: String? = null,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false
)
