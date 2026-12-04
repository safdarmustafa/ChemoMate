package com.chemomate.app.domain.repository

import com.chemomate.app.domain.model.SymptomEntry
import kotlinx.coroutines.flow.Flow

interface SymptomRepository {
    fun getSymptoms(patientUid: String): Flow<List<SymptomEntry>>
    suspend fun addSymptom(entry: SymptomEntry): Result<Unit>
    suspend fun deleteSymptom(patientUid: String, symptomId: String): Result<Unit>
}
