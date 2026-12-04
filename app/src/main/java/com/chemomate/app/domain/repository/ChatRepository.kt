package com.chemomate.app.domain.repository

import com.chemomate.app.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getChatMessages(patientUid: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(message: ChatMessage): Result<Unit>
    suspend fun clearChat(patientUid: String): Result<Unit>
}
