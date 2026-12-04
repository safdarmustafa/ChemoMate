package com.chemomate.app.domain.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "patient",
    val createdAt: Long = System.currentTimeMillis(),
    val shareCode: String? = null,
    val linkedPatientUid: String? = null
)
