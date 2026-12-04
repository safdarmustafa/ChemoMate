package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.SymptomEntry
import com.chemomate.app.domain.repository.SymptomRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SymptomRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : SymptomRepository {

    override fun getSymptoms(patientUid: String): Flow<List<SymptomEntry>> {
        val query = firestoreDataSource.symptomsCollection(patientUid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
        return firestoreDataSource.observeQuery(query).map { snapshot ->
            snapshot.toObjects(SymptomEntry::class.java)
        }
    }

    override suspend fun addSymptom(entry: SymptomEntry): Result<Unit> = runCatching {
        val collection = firestoreDataSource.symptomsCollection(entry.patientUid)
        val docRef = if (entry.id.isBlank()) collection.document() else collection.document(entry.id)
        val entryWithId = if (entry.id.isBlank()) entry.copy(id = docRef.id) else entry
        docRef.set(entryWithId).await()
    }

    override suspend fun deleteSymptom(patientUid: String, symptomId: String): Result<Unit> = runCatching {
        firestoreDataSource.symptomsCollection(patientUid)
            .document(symptomId)
            .delete()
            .await()
    }
}
