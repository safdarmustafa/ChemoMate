package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.TreatmentEvent
import com.chemomate.app.domain.repository.TreatmentRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TreatmentRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : TreatmentRepository {

    override fun getTreatments(patientUid: String): Flow<List<TreatmentEvent>> {
        val query = firestoreDataSource.treatmentsCollection(patientUid)
            .orderBy("date", Query.Direction.ASCENDING)
        return firestoreDataSource.observeQuery(query).map { snapshot ->
            snapshot.toObjects(TreatmentEvent::class.java)
        }
    }

    override suspend fun addTreatment(event: TreatmentEvent): Result<Unit> = runCatching {
        val collection = firestoreDataSource.treatmentsCollection(event.patientUid)
        val docRef = if (event.id.isBlank()) collection.document() else collection.document(event.id)
        val eventWithId = if (event.id.isBlank()) event.copy(id = docRef.id) else event
        docRef.set(eventWithId).await()
    }

    override suspend fun updateTreatment(patientUid: String, event: TreatmentEvent): Result<Unit> = runCatching {
        firestoreDataSource.treatmentsCollection(patientUid)
            .document(event.id)
            .set(event)
            .await()
    }

    override suspend fun deleteTreatment(patientUid: String, eventId: String): Result<Unit> = runCatching {
        firestoreDataSource.treatmentsCollection(patientUid)
            .document(eventId)
            .delete()
            .await()
    }
}
