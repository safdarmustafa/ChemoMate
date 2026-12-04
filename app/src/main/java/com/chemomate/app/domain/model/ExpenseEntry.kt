package com.chemomate.app.domain.model

data class ExpenseEntry(
    val id: String = "",
    val patientUid: String = "",
    val category: String = "other",
    val amount: Double = 0.0,
    val description: String = "",
    val date: Long = System.currentTimeMillis()
)
