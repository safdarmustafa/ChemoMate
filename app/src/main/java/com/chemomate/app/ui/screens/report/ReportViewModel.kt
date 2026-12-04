package com.chemomate.app.ui.screens.report

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.BuildConfig
import com.chemomate.app.data.remote.GeminiApiService
import com.chemomate.app.data.remote.dto.GeminiContent
import com.chemomate.app.data.remote.dto.GeminiPart
import com.chemomate.app.data.remote.dto.GeminiRequest
import com.chemomate.app.domain.model.MedicalReport
import com.chemomate.app.domain.model.PatientProfile
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.PatientRepository
import com.chemomate.app.domain.repository.ReportRepository
import com.chemomate.app.util.PdfTextExtractor
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class ReportSection(
    val title: String,
    val content: String
)

data class ReportUiState(
    val step: ReportStep = ReportStep.SELECT_IMAGE,
    val imageUri: Uri? = null,
    val extractedText: String = "",
    val aiExplanation: String = "",
    val sections: List<ReportSection> = emptyList(),
    val reportType: String = "other",
    val isProcessing: Boolean = false,
    val error: String? = null,
    val savedReportId: String? = null,
    val fileName: String? = null
)

enum class ReportStep { SELECT_IMAGE, ANALYZING, RESULT }

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val patientRepository: PatientRepository,
    private val reportRepository: ReportRepository,
    private val geminiApiService: GeminiApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState = _uiState.asStateFlow()

    fun onImageSelected(uri: Uri, context: android.content.Context) {
        processFile(uri, context, isPdf = false)
    }

    fun onDocumentSelected(uri: Uri, context: android.content.Context) {
        val mimeType = context.contentResolver.getType(uri) ?: ""
        val isPdf = mimeType == "application/pdf"
        val fileName = try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) it.getString(nameIndex) else null
                } else null
            }
        } catch (_: Exception) { null }

        processFile(uri, context, isPdf = isPdf, fileName = fileName)
    }

    private fun processFile(uri: Uri, context: android.content.Context, isPdf: Boolean, fileName: String? = null) {
        _uiState.value = _uiState.value.copy(
            imageUri = uri,
            step = ReportStep.ANALYZING,
            isProcessing = true,
            error = null,
            fileName = fileName
        )
        viewModelScope.launch {
            try {
                val extractedText = if (isPdf) {
                    PdfTextExtractor.extractText(context, uri)
                } else {
                    val image = InputImage.fromFilePath(context, uri)
                    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    recognizer.process(image).await().text
                }

                if (extractedText.isBlank()) {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        step = ReportStep.SELECT_IMAGE,
                        error = "No text found. Try a clearer image or a text-based PDF."
                    )
                    return@launch
                }

                _uiState.value = _uiState.value.copy(extractedText = extractedText)

                val uid = authRepository.currentUserId ?: ""
                val profile = try {
                    patientRepository.getPatientProfile(uid).firstOrNull()
                } catch (_: Exception) { null }

                val explanation = withTimeout(60_000L) {
                    getAiExplanation(extractedText, profile)
                }

                val sections = parseSections(explanation)

                _uiState.value = _uiState.value.copy(
                    aiExplanation = explanation,
                    sections = sections,
                    step = ReportStep.RESULT,
                    isProcessing = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    step = ReportStep.SELECT_IMAGE,
                    error = e.message ?: "Failed to process file"
                )
            }
        }
    }

    private suspend fun getAiExplanation(ocrText: String, profile: PatientProfile?): String {
        val systemPrompt = buildString {
            append("You are a compassionate medical report explainer helping cancer patients understand their reports. ")
            if (profile != null) {
                append("Patient context: ${profile.cancerType} cancer, ${profile.cancerStage}. ")
            }
            append("RULES: ")
            append("1. Use simple language a non-medical person understands. ")
            append("2. If you use a medical term, immediately explain it in parentheses. ")
            append("3. Be warm and reassuring but honest. ")
            append("4. Do NOT use markdown formatting like *, **, #, or bullet symbols. ")
            append("5. Use plain text only. Use new lines to separate points. ")
            append("6. Structure your response with these EXACT section headers on their own line: ")
            append("[SUMMARY] then a brief 2-3 sentence overview. ")
            append("[KEY FINDINGS] then list each finding on its own line, numbered like 1. 2. 3. ")
            append("[WHAT THIS MEANS] then explain in simple terms what these results mean for the patient. ")
            append("[QUESTIONS FOR YOUR DOCTOR] then list 3-4 specific questions the patient should ask. ")
            append("[DISCLAIMER] then a brief note that this is AI-generated and not medical advice. ")
            append("7. Keep each section concise. No section should exceed 150 words.")
        }

        val request = GeminiRequest(
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = "Please explain this medical report:\n\n$ocrText"))
                )
            )
        )

        val response = geminiApiService.generateContent(
            apiKey = BuildConfig.GEMINI_API_KEY,
            request = request
        )

        return response.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?: "Unable to generate explanation. Please show this report to your doctor."
    }

    private fun parseSections(raw: String): List<ReportSection> {
        val cleaned = raw
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("\\*([^*]+)\\*"), "$1")
            .replace(Regex("^#{1,6}\\s+", RegexOption.MULTILINE), "")
            .replace(Regex("^[•\\-]\\s+", RegexOption.MULTILINE), "")
            .trim()

        val sectionHeaders = listOf(
            "[SUMMARY]" to "Summary",
            "[KEY FINDINGS]" to "Key Findings",
            "[WHAT THIS MEANS]" to "What This Means",
            "[QUESTIONS FOR YOUR DOCTOR]" to "Questions for Your Doctor",
            "[DISCLAIMER]" to "Important Disclaimer"
        )

        val sections = mutableListOf<ReportSection>()

        val headerPositions = sectionHeaders.mapNotNull { (tag, title) ->
            val idx = cleaned.indexOf(tag, ignoreCase = true)
            if (idx >= 0) Triple(idx, tag, title) else null
        }.sortedBy { it.first }

        if (headerPositions.isEmpty()) {
            sections.add(ReportSection("Report Analysis", cleaned))
            return sections
        }

        for (i in headerPositions.indices) {
            val (pos, tag, title) = headerPositions[i]
            val contentStart = pos + tag.length
            val contentEnd = if (i + 1 < headerPositions.size) headerPositions[i + 1].first else cleaned.length
            val content = cleaned.substring(contentStart, contentEnd).trim()
            if (content.isNotBlank()) {
                sections.add(ReportSection(title, content))
            }
        }

        return sections.ifEmpty { listOf(ReportSection("Report Analysis", cleaned)) }
    }

    fun updateReportType(type: String) {
        _uiState.value = _uiState.value.copy(reportType = type)
    }

    fun saveReport(onSaved: (String) -> Unit) {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _uiState.value = _uiState.value.copy(error = "Not signed in")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null)
            try {
                withTimeout(30_000L) {
                    val report = MedicalReport(
                        patientUid = uid,
                        imageUrl = "",
                        extractedText = _uiState.value.extractedText,
                        aiExplanation = _uiState.value.aiExplanation,
                        reportType = _uiState.value.reportType,
                        title = "${_uiState.value.reportType.replace("_", " ").replaceFirstChar { it.uppercase() }} Report"
                    )
                    reportRepository.saveReport(report)
                        .onSuccess { generatedId ->
                            _uiState.value = _uiState.value.copy(isProcessing = false, savedReportId = generatedId)
                            onSaved(generatedId)
                        }
                        .onFailure { e ->
                            _uiState.value = _uiState.value.copy(isProcessing = false, error = e.message ?: "Save failed")
                        }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = if (e is kotlinx.coroutines.TimeoutCancellationException)
                        "Save timed out. Check your internet connection."
                    else e.message ?: "Something went wrong"
                )
            }
        }
    }

    fun reset() {
        _uiState.value = ReportUiState()
    }
}
