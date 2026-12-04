package com.chemomate.app.ui.screens.symptom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.SymptomEntry
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.SymptomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class SymptomLogState(
    val painLevel: Int = 0,
    val painLocation: String = "",
    val nausea: Int = 0,
    val fatigue: Int = 0,
    val appetite: Int = 0,
    val sleep: Int = 0,
    val mood: String = "okay",
    val notes: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SymptomViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val symptomRepository: SymptomRepository
) : ViewModel() {

    private val _logState = MutableStateFlow(SymptomLogState())
    val logState = _logState.asStateFlow()

    private val _symptoms = MutableStateFlow<List<SymptomEntry>>(emptyList())
    val symptoms = _symptoms.asStateFlow()

    init {
        loadSymptoms()
    }

    private fun loadSymptoms() {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            symptomRepository.getSymptoms(uid)
                .catch { /* ignore load errors */ }
                .collectLatest { list ->
                    _symptoms.value = list
                }
        }
    }

    fun updatePainLevel(level: Int) { _logState.value = _logState.value.copy(painLevel = level) }
    fun updatePainLocation(loc: String) { _logState.value = _logState.value.copy(painLocation = loc) }
    fun updateNausea(v: Int) { _logState.value = _logState.value.copy(nausea = v) }
    fun updateFatigue(v: Int) { _logState.value = _logState.value.copy(fatigue = v) }
    fun updateAppetite(v: Int) { _logState.value = _logState.value.copy(appetite = v) }
    fun updateSleep(v: Int) { _logState.value = _logState.value.copy(sleep = v) }
    fun updateMood(mood: String) { _logState.value = _logState.value.copy(mood = mood) }
    fun updateNotes(notes: String) { _logState.value = _logState.value.copy(notes = notes) }

    fun saveSymptom() {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _logState.value = _logState.value.copy(error = "Not signed in")
            return
        }
        val s = _logState.value
        viewModelScope.launch {
            _logState.value = s.copy(isLoading = true, error = null)
            try {
                withTimeout(15_000L) {
                    val entry = SymptomEntry(
                        patientUid = uid,
                        painLevel = s.painLevel,
                        painLocation = s.painLocation.ifBlank { null },
                        nausea = s.nausea,
                        fatigue = s.fatigue,
                        appetite = s.appetite,
                        sleep = s.sleep,
                        mood = s.mood,
                        notes = s.notes.ifBlank { null }
                    )
                    symptomRepository.addSymptom(entry)
                        .onSuccess {
                            _logState.value = SymptomLogState(isSaved = true)
                        }
                        .onFailure { e ->
                            _logState.value = s.copy(isLoading = false, error = e.message ?: "Failed to save")
                        }
                }
            } catch (e: Exception) {
                _logState.value = s.copy(
                    isLoading = false,
                    error = if (e is kotlinx.coroutines.TimeoutCancellationException)
                        "Save timed out. Check your internet connection."
                    else e.message ?: "Something went wrong"
                )
            }
        }
    }
}
