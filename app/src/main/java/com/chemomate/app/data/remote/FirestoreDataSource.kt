package com.chemomate.app.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun usersCollection() = firestore.collection("users")
    fun patientsCollection() = firestore.collection("patients")

    fun symptomsCollection(patientUid: String) =
        patientsCollection().document(patientUid).collection("symptoms")

    fun treatmentsCollection(patientUid: String) =
        patientsCollection().document(patientUid).collection("treatments")

    fun reportsCollection(patientUid: String) =
        patientsCollection().document(patientUid).collection("reports")

    fun chatsCollection(patientUid: String) =
        patientsCollection().document(patientUid).collection("chats")

    fun expensesCollection(patientUid: String) =
        patientsCollection().document(patientUid).collection("expenses")

    fun journalCollection(patientUid: String) =
        patientsCollection().document(patientUid).collection("journal")

    fun observeDocument(collectionPath: String, docId: String): Flow<DocumentSnapshot?> = callbackFlow {
        val listener = firestore.collection(collectionPath).document(docId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot)
            }
        awaitClose { listener.remove() }
    }

    fun observeQuery(query: Query): Flow<QuerySnapshot> = callbackFlow {
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            snapshot?.let { trySend(it) }
        }
        awaitClose { listener.remove() }
    }
}
