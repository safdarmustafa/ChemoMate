package com.chemomate.app.domain.model

data class PatientProfile(
    val uid: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val cancerType: String = "",
    val cancerStage: String = "",
    val diagnosisDate: Long = 0L,
    val hospital: String = "",
    val oncologistName: String = "",
    val treatmentProtocol: String = "",
    val role: String = "patient",
    val shareCode: String? = null,
    val linkedCaregivers: List<String> = emptyList()
)
