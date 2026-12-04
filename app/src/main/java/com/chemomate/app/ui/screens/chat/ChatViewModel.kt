package com.chemomate.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.BuildConfig
import com.chemomate.app.data.remote.GeminiApiService
import com.chemomate.app.data.remote.dto.GeminiContent
import com.chemomate.app.data.remote.dto.GeminiPart
import com.chemomate.app.data.remote.dto.GeminiRequest
import com.chemomate.app.domain.model.ChatMessage
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.ChatRepository
import com.chemomate.app.domain.repository.PatientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isSending: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val chatRepository: ChatRepository,
    private val patientRepository: PatientRepository,
    private val geminiApiService: GeminiApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow()

    private var systemPrompt = ""

    init {
        loadMessages()
        loadPatientContext()
    }

    private fun loadMessages() {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            chatRepository.getChatMessages(uid)
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collectLatest { messages ->
                    _uiState.value = _uiState.value.copy(messages = messages, isLoading = false)
                }
        }
    }

    private fun loadPatientContext() {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            val profile = try {
                patientRepository.getPatientProfile(uid).firstOrNull()
            } catch (_: Exception) { null }

            systemPrompt = buildString {
                append("You are a compassionate AI health companion for cancer patients. ")
                if (profile != null) {
                    append("Patient context: ${profile.cancerType} cancer, ${profile.cancerStage}. ")
                    if (profile.treatmentProtocol.isNotBlank()) {
                        append("Current treatment: ${profile.treatmentProtocol}. ")
                    }
                }
                append("Provide supportive, evidence-based information about cancer care, ")
                append("chemotherapy side effects, nutrition, mental health, and wellness. ")
                append("Use simple, warm language. Keep responses concise (under 200 words). ")
                append("IMPORTANT: Always remind users this is informational only and to consult their doctor. ")
                append("Do NOT use markdown formatting like *, **, # or bullet symbols. Use plain text only.")
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isSending) return
        val uid = authRepository.currentUserId ?: return

        _uiState.value = _uiState.value.copy(inputText = "", isSending = true, error = null)

        viewModelScope.launch {
            try {
                val userMessage = ChatMessage(patientUid = uid, role = "user", content = text)
                chatRepository.sendMessage(userMessage)

                val recentMessages = _uiState.value.messages.takeLast(10) + userMessage
                val contents = recentMessages.map { msg ->
                    GeminiContent(
                        role = if (msg.role == "user") "user" else "model",
                        parts = listOf(GeminiPart(text = msg.content))
                    )
                }

                val request = GeminiRequest(
                    systemInstruction = GeminiContent(
                        parts = listOf(GeminiPart(text = systemPrompt))
                    ),
                    contents = contents
                )

                val response = withTimeout(60_000L) {
                    geminiApiService.generateContent(
                        apiKey = BuildConfig.GEMINI_API_KEY,
                        request = request
                    )
                }

                val aiText = response.candidates
                    ?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
                    ?.replace(Regex("\\*([^*]+)\\*"), "$1")
                    ?.replace(Regex("^#{1,6}\\s+", RegexOption.MULTILINE), "")
                    ?: "I'm sorry, I couldn't process that. Please try again."

                val aiMessage = ChatMessage(patientUid = uid, role = "assistant", content = aiText)
                chatRepository.sendMessage(aiMessage)

                _uiState.value = _uiState.value.copy(isSending = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSending = false,
                    error = "Failed to get response. Please try again."
                )
            }
        }
    }

    fun clearChat() {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            chatRepository.clearChat(uid)
        }
    }
}
