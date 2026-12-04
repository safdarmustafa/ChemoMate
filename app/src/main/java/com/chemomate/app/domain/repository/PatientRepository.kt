package com.chemomate.app.domain.repository

import com.chemomate.app.domain.model.PatientProfile
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun getPatientProfile(uid: String): Flow<PatientProfile?>
    suspend fun savePatientProfile(profile: PatientProfile): Result<Unit>
    suspend fun updatePatientProfile(uid: String, fields: Map<String, Any>): Result<Unit>
}
