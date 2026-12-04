package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.JournalEntry
import com.chemomate.app.domain.repository.JournalRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : JournalRepository {

    override fun getEntries(patientUid: String): Flow<List<JournalEntry>> {
        val query = firestoreDataSource.journalCollection(patientUid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
        return firestoreDataSource.observeQuery(query).map { snapshot ->
            snapshot.toObjects(JournalEntry::class.java)
        }
    }

    override suspend fun addEntry(entry: JournalEntry): Result<Unit> = runCatching {
        val collection = firestoreDataSource.journalCollection(entry.patientUid)
        val docRef = collection.document()
        val entryWithId = entry.copy(id = docRef.id)
        docRef.set(entryWithId).await()
    }

    override suspend fun deleteEntry(patientUid: String, entryId: String): Result<Unit> = runCatching {
        firestoreDataSource.journalCollection(patientUid).document(entryId).delete().await()
    }
}
