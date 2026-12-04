package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.ChatMessage
import com.chemomate.app.domain.repository.ChatRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : ChatRepository {

    override fun getChatMessages(patientUid: String): Flow<List<ChatMessage>> {
        val query = firestoreDataSource.chatsCollection(patientUid)
            .orderBy("timestamp", Query.Direction.ASCENDING)
        return firestoreDataSource.observeQuery(query).map { snapshot ->
            snapshot.toObjects(ChatMessage::class.java)
        }
    }

    override suspend fun sendMessage(message: ChatMessage): Result<Unit> = runCatching {
        val collection = firestoreDataSource.chatsCollection(message.patientUid)
        val docRef = collection.document()
        val msgWithId = message.copy(id = docRef.id)
        docRef.set(msgWithId).await()
    }

    override suspend fun clearChat(patientUid: String): Result<Unit> = runCatching {
        val collection = firestoreDataSource.chatsCollection(patientUid)
        val snapshot = collection.get().await()
        snapshot.documents.forEach { it.reference.delete().await() }
    }
}
