package com.chemomate.app.domain.repository

import com.chemomate.app.domain.model.TreatmentEvent
import kotlinx.coroutines.flow.Flow

interface TreatmentRepository {
    fun getTreatments(patientUid: String): Flow<List<TreatmentEvent>>
    suspend fun addTreatment(event: TreatmentEvent): Result<Unit>
    suspend fun updateTreatment(patientUid: String, event: TreatmentEvent): Result<Unit>
    suspend fun deleteTreatment(patientUid: String, eventId: String): Result<Unit>
}
