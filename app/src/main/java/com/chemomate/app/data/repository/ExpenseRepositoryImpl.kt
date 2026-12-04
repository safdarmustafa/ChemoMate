package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.ExpenseEntry
import com.chemomate.app.domain.repository.ExpenseRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : ExpenseRepository {

    override fun getExpenses(patientUid: String): Flow<List<ExpenseEntry>> {
        val query = firestoreDataSource.expensesCollection(patientUid)
            .orderBy("date", Query.Direction.DESCENDING)
        return firestoreDataSource.observeQuery(query).map { snapshot ->
            snapshot.toObjects(ExpenseEntry::class.java)
        }
    }

    override suspend fun addExpense(entry: ExpenseEntry): Result<Unit> = runCatching {
        val collection = firestoreDataSource.expensesCollection(entry.patientUid)
        val docRef = collection.document()
        val entryWithId = entry.copy(id = docRef.id)
        docRef.set(entryWithId).await()
    }

    override suspend fun deleteExpense(patientUid: String, expenseId: String): Result<Unit> = runCatching {
        firestoreDataSource.expensesCollection(patientUid).document(expenseId).delete().await()
    }
}
